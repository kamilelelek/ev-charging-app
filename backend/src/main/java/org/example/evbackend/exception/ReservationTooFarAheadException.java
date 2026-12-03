package org.example.evbackend.exception;

import java.time.Instant;
import java.time.LocalDate;

public class ReservationTooFarAheadException extends RuntimeException {

    public ReservationTooFarAheadException(Instant start, LocalDate latestDay) {
        super("Reservation start %s is too far ahead, the latest bookable day is %s".formatted(start, latestDay));
    }
}
