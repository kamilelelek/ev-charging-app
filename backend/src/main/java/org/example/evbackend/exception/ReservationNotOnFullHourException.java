package org.example.evbackend.exception;

import java.time.Instant;

public class ReservationNotOnFullHourException extends RuntimeException {

    public ReservationNotOnFullHourException(Instant start) {
        super("Reservation must start on a full hour, got %s".formatted(start));
    }
}
