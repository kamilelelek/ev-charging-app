package org.example.evbackend.service.reservation;

import org.example.evbackend.dto.reservation.CreateReservationRequest;
import org.example.evbackend.dto.reservation.ReservationDto;
import org.example.evbackend.exception.InvalidDateRangeException;
import org.example.evbackend.exception.ReservationConflictException;
import org.example.evbackend.exception.ReservationInPastException;
import org.example.evbackend.exception.ReservationNotOnFullHourException;
import org.example.evbackend.exception.ReservationTooFarAheadException;
import org.example.evbackend.mapper.reservation.ReservationMapper;
import org.example.evbackend.model.charger.Charger;
import org.example.evbackend.model.reservation.Reservation;
import org.example.evbackend.model.reservation.ReservationStatus;
import org.example.evbackend.repository.reservation.ReservationRepository;
import org.example.evbackend.service.charger.ChargerService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {
    private static final Instant NOW = Instant.parse("2030-01-01T08:15:00Z");
    private static final Long CHARGER_ID = 1L;
    private static final UUID CLIENT_TOKEN = UUID.randomUUID();
    private static final ZoneId UK = ZoneId.of("Europe/London");
    private static final int MAX_DAYS_AHEAD = 7;

    @Mock
    private ReservationRepository reservationRepository;

    @Mock
    private ChargerService chargerService;

    private ReservationService service;

    @BeforeEach
    void setUp() {
        service = serviceAt(NOW);
    }

    private ReservationService serviceAt(Instant now) {
        return new ReservationService(reservationRepository, chargerService, new ReservationMapper(),
                Clock.fixed(now, ZoneOffset.UTC), UK, MAX_DAYS_AHEAD);
    }

    @Test
    void createsActiveReservationEndingAfterRequestedHours() {
        // given
        Instant start = Instant.parse("2030-01-01T10:00:00Z");
        given(chargerService.lockReservableCharger(CHARGER_ID)).willReturn(Charger.builder().id(CHARGER_ID).build());
        given(reservationRepository.existsActiveOverlap(CHARGER_ID, start, start.plusSeconds(3 * 3600)))
                .willReturn(false);
        given(reservationRepository.save(any(Reservation.class))).willAnswer(invocation -> invocation.getArgument(0));

        // when
        ReservationDto result = service.createReservation(
                new CreateReservationRequest(CHARGER_ID, start, 3), CLIENT_TOKEN);

        // then
        assertThat(result.chargerId()).isEqualTo(CHARGER_ID);
        assertThat(result.start()).isEqualTo(start);
        assertThat(result.end()).isEqualTo(Instant.parse("2030-01-01T13:00:00Z"));
        assertThat(result.status()).isEqualTo(ReservationStatus.ACTIVE);
        then(reservationRepository).should().save(argThat(saved -> CLIENT_TOKEN.equals(saved.getClientToken())));
    }

    @ParameterizedTest(name = "start {0}")
    @ValueSource(strings = {"2030-01-01T10:30:00Z", "2030-01-01T10:00:01Z"})
    void rejectsStartNotOnFullHourBeforeTouchingTheDatabase(Instant start) {
        // when & then
        assertThatThrownBy(() -> service.createReservation(
                new CreateReservationRequest(CHARGER_ID, start, 1), CLIENT_TOKEN))
                .isInstanceOf(ReservationNotOnFullHourException.class);

        then(chargerService).should(never()).lockReservableCharger(anyLong());
    }

    @Test
    void rejectsCurrentHourThatHasAlreadyStarted() {
        // given
        Instant startOfCurrentHour = Instant.parse("2030-01-01T08:00:00Z");

        // when & then
        assertThatThrownBy(() -> service.createReservation(
                new CreateReservationRequest(CHARGER_ID, startOfCurrentHour, 1), CLIENT_TOKEN))
                .isInstanceOf(ReservationInPastException.class);
    }

    @ParameterizedTest(name = "now {0}, start {1}")
    @CsvSource({
            "2030-01-01T08:15:00Z, 2030-01-08T23:00:00Z",
            "2030-07-01T08:15:00Z, 2030-07-08T22:00:00Z"
    })
    void acceptsStartOnTheLastBookableUkDay(Instant now, Instant start) {
        // given
        ReservationService serviceNow = serviceAt(now);
        given(chargerService.lockReservableCharger(CHARGER_ID)).willReturn(Charger.builder().id(CHARGER_ID).build());
        given(reservationRepository.save(any(Reservation.class))).willAnswer(invocation -> invocation.getArgument(0));

        // when
        ReservationDto result = serviceNow.createReservation(
                new CreateReservationRequest(CHARGER_ID, start, 1), CLIENT_TOKEN);

        // then
        assertThat(result.start()).isEqualTo(start);
    }

    @ParameterizedTest(name = "now {0}, start {1}")
    @CsvSource({
            "2030-01-01T08:15:00Z, 2030-01-09T00:00:00Z",
            "2030-07-01T08:15:00Z, 2030-07-08T23:00:00Z"
    })
    void rejectsStartAfterTheLastBookableUkDayBeforeTouchingTheDatabase(Instant now, Instant start) {
        // given
        ReservationService serviceNow = serviceAt(now);

        // when & then
        assertThatThrownBy(() -> serviceNow.createReservation(
                new CreateReservationRequest(CHARGER_ID, start, 1), CLIENT_TOKEN))
                .isInstanceOf(ReservationTooFarAheadException.class);

        then(chargerService).should(never()).lockReservableCharger(anyLong());
    }

    @Test
    void rejectsOverlappingReservationWithoutSaving() {
        // given
        Instant start = Instant.parse("2030-01-01T10:00:00Z");
        given(chargerService.lockReservableCharger(CHARGER_ID)).willReturn(Charger.builder().id(CHARGER_ID).build());
        given(reservationRepository.existsActiveOverlap(any(), any(), any())).willReturn(true);

        // when & then
        assertThatThrownBy(() -> service.createReservation(
                new CreateReservationRequest(CHARGER_ID, start, 2), CLIENT_TOKEN))
                .isInstanceOf(ReservationConflictException.class);

        then(reservationRepository).should(never()).save(any());
    }

    @ParameterizedTest(name = "from {0} to {1}")
    @CsvSource({
            "2030-01-01T10:00:00Z, 2030-01-01T10:00:00Z",
            "2030-01-02T00:00:00Z, 2030-01-01T00:00:00Z",
            "2030-01-01T00:00:00Z, 2030-02-01T00:00:01Z"
    })
    void rejectsEmptyReversedOrTooLongCalendarRange(Instant from, Instant to) {
        // when & then
        assertThatThrownBy(() -> service.getReservations(CHARGER_ID, from, to))
                .isInstanceOf(InvalidDateRangeException.class);

        then(reservationRepository).should(never()).findActiveInRange(any(), any(), any());
    }
}
