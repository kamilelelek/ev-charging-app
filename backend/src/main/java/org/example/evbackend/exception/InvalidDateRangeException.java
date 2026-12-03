package org.example.evbackend.exception;

import java.time.Duration;
import java.time.Instant;

public class InvalidDateRangeException extends RuntimeException {

    public InvalidDateRangeException(Instant from, Instant to, Duration maxRange) {
        super("Invalid range %s - %s: 'from' must be before 'to' and the range cannot exceed %d days"
                .formatted(from, to, maxRange.toDays()));
    }
}
