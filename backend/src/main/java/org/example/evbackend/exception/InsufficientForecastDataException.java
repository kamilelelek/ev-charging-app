package org.example.evbackend.exception;

public class InsufficientForecastDataException extends RuntimeException {

    public InsufficientForecastDataException(int requiredIntervals, int availableIntervals) {
        super("Forecast contains %d intervals, at least %d required"
                .formatted(availableIntervals, requiredIntervals));
    }
}
