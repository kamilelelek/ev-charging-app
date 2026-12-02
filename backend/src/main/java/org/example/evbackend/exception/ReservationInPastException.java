package org.example.evbackend.exception;

import java.time.Instant;

public class ReservationInPastException extends RuntimeException {

    public ReservationInPastException(Instant start, Instant now) {
        super("Reservation start %s is in the past (current time %s)".formatted(start, now));
    }
}
