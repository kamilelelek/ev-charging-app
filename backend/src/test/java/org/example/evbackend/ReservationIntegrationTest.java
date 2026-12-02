package org.example.evbackend;

import org.example.evbackend.dto.reservation.CreateReservationRequest;
import org.example.evbackend.model.charger.Charger;
import org.example.evbackend.model.reservation.Reservation;
import org.example.evbackend.repository.charger.ChargerRepository;
import org.example.evbackend.repository.reservation.ReservationRepository;
import org.example.evbackend.service.reservation.ReservationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.Primary;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import({TestcontainersConfiguration.class, ReservationIntegrationTest.FixedClockConfig.class})
class ReservationIntegrationTest {
    private static final Instant NOW = Instant.parse("2030-01-01T08:00:00Z");
    // ids from V2__insert_chargers.sql
    private static final long PUBLIC_CHARGER_ID = 1L;
    private static final long PRIVATE_CHARGER_ID = 4L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ReservationService reservationService;

    @Autowired
    private ReservationRepository reservationRepository;

    @Autowired
    private ChargerRepository chargerRepository;

    @TestConfiguration(proxyBeanMethods = false)
    static class FixedClockConfig {

        @Bean
        @Primary
        Clock fixedClock() {
            return Clock.fixed(NOW, ZoneOffset.UTC);
        }
    }

    @BeforeEach
    void cleanReservations() {
        reservationRepository.deleteAll();
    }

    @Test
    void rejectsOverlappingReservationButAllowsAdjacentOne() throws Exception {
        // given
        reserve(PUBLIC_CHARGER_ID, "2030-01-01T10:00:00Z", 2).andExpect(status().isCreated());

        // when & then
        reserve(PUBLIC_CHARGER_ID, "2030-01-01T12:00:00Z", 1).andExpect(status().isCreated());
        reserve(PUBLIC_CHARGER_ID, "2030-01-01T11:00:00Z", 2).andExpect(status().isConflict());
    }

    @Test
    void cancelledReservationFreesTheSlotAndDisappearsFromCalendar() throws Exception {
        // given
        reserve(PUBLIC_CHARGER_ID, "2030-01-01T10:00:00Z", 2).andExpect(status().isCreated());
        Long reservationId = reservationRepository.findAll().getFirst().getId();

        // when
        mockMvc.perform(post("/api/reservations/{id}/cancel", reservationId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));

        // then
        reserve(PUBLIC_CHARGER_ID, "2030-01-01T10:00:00Z", 2).andExpect(status().isCreated());
        mockMvc.perform(get("/api/reservations")
                        .param("chargerId", String.valueOf(PUBLIC_CHARGER_ID))
                        .param("from", "2030-01-01T00:00:00Z")
                        .param("to", "2030-01-02T00:00:00Z"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void rejectsReservationOnPrivateCharger() throws Exception {
        // when & then
        reserve(PRIVATE_CHARGER_ID, "2030-01-01T10:00:00Z", 1)
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.detail").value("Charger 4 is private and cannot be reserved"));
    }

    @ParameterizedTest(name = "hours {0}")
    @ValueSource(ints = {0, 7})
    void rejectsDurationOutsideOneToSixHours(int hours) throws Exception {
        // when & then
        reserve(PUBLIC_CHARGER_ID, "2030-01-01T10:00:00Z", hours).andExpect(status().isBadRequest());
        assertThat(reservationRepository.count()).isZero();
    }

    @Test
    void acceptsOnlyOneOfTwoConcurrentReservationsForTheSameSlot() throws Exception {
        // given
        CreateReservationRequest request =
                new CreateReservationRequest(PUBLIC_CHARGER_ID, Instant.parse("2030-01-01T10:00:00Z"), 2);
        CyclicBarrier bothReady = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);

        // when
        List<Future<String>> results;
        try {
            results = executor.invokeAll(List.of(
                    () -> reserveConcurrently(request, bothReady),
                    () -> reserveConcurrently(request, bothReady)));
        } finally {
            executor.shutdown();
        }

        // then
        assertThat(results.stream().map(this::resultOf))
                .containsExactlyInAnyOrder("CREATED", "ReservationConflictException");
        assertThat(reservationRepository.count()).isEqualTo(1);
    }

    @Test
    void databaseRejectsOverlapEvenWhenServiceChecksAreBypassed() {
        // given
        Charger charger = chargerRepository.findById(PUBLIC_CHARGER_ID).orElseThrow();
        reservationRepository.saveAndFlush(reservation(charger, "2030-01-01T10:00:00Z", "2030-01-01T12:00:00Z"));

        // when & then
        assertThatThrownBy(() -> reservationRepository.saveAndFlush(
                reservation(charger, "2030-01-01T11:00:00Z", "2030-01-01T13:00:00Z")))
                .isInstanceOf(DataIntegrityViolationException.class)
                .hasMessageContaining("excl_reservations_no_overlap");
    }

    private ResultActions reserve(long chargerId, String start, int hours) throws Exception {
        return mockMvc.perform(post("/api/reservations")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"chargerId": %d, "start": "%s", "hours": %d}
                        """.formatted(chargerId, start, hours)));
    }

    private String reserveConcurrently(CreateReservationRequest request, CyclicBarrier bothReady) throws Exception {
        bothReady.await();
        try {
            reservationService.createReservation(request);
            return "CREATED";
        } catch (RuntimeException e) {
            return e.getClass().getSimpleName();
        }
    }

    private String resultOf(Future<String> future) {
        try {
            return future.get();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static Reservation reservation(Charger charger, String start, String end) {
        return Reservation.builder()
                .charger(charger)
                .startTime(Instant.parse(start))
                .endTime(Instant.parse(end))
                .build();
    }
}
