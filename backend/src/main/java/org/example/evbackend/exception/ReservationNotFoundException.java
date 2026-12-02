package org.example.evbackend.exception;

public class ReservationNotFoundException extends RuntimeException {

    public ReservationNotFoundException(Long reservationId) {
        super("Reservation %d not found".formatted(reservationId));
    }
}
