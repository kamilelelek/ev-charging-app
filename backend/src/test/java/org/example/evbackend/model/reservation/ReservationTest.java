package org.example.evbackend.model.reservation;

import org.example.evbackend.exception.ReservationAlreadyCancelledException;
import org.example.evbackend.exception.ReservationAlreadyStartedException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationTest {
    private static final Instant START = Instant.parse("2030-01-01T10:00:00Z");

    @Test
    void cancelsReservationBeforeItStarts() {
        // given
        Reservation reservation = reservation();
        Instant now = START.minusSeconds(60);

        // when
        reservation.cancel(now);

        // then
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.CANCELLED);
        assertThat(reservation.getCancelledAt()).isEqualTo(now);
    }

    @Test
    void rejectsCancellingTwice() {
        // given
        Reservation reservation = reservation();
        reservation.cancel(START.minusSeconds(60));

        // when & then
        assertThatThrownBy(() -> reservation.cancel(START.minusSeconds(30)))
                .isInstanceOf(ReservationAlreadyCancelledException.class);
    }

    @ParameterizedTest(name = "now {0}")
    @ValueSource(strings = {"2030-01-01T10:00:00Z", "2030-01-01T10:30:00Z"})
    void rejectsCancellingReservationThatHasStarted(Instant now) {
        // given
        Reservation reservation = reservation();

        // when & then
        assertThatThrownBy(() -> reservation.cancel(now))
                .isInstanceOf(ReservationAlreadyStartedException.class);
        assertThat(reservation.getStatus()).isEqualTo(ReservationStatus.ACTIVE);
    }

    private static Reservation reservation() {
        return Reservation.builder()
                .startTime(START)
                .endTime(START.plusSeconds(3600))
                .build();
    }
}
