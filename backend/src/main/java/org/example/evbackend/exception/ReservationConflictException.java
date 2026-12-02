package org.example.evbackend.exception;

import java.time.Instant;

public class ReservationConflictException extends RuntimeException {

    public ReservationConflictException(Long chargerId, Instant start, Instant end) {
        super("Charger %d is already reserved between %s and %s".formatted(chargerId, start, end));
    }
}
