package org.example.evbackend.exception;

import java.time.Instant;

public class ReservationAlreadyStartedException extends RuntimeException {

    public ReservationAlreadyStartedException(Long reservationId, Instant startTime) {
        super("Reservation %d started at %s and can no longer be cancelled"
                .formatted(reservationId, startTime));
    }
}
