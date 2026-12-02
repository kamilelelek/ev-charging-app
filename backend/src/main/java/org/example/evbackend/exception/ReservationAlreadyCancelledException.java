package org.example.evbackend.exception;

public class ReservationAlreadyCancelledException extends RuntimeException {

    public ReservationAlreadyCancelledException(Long reservationId) {
        super("Reservation %d is already cancelled".formatted(reservationId));
    }
}
