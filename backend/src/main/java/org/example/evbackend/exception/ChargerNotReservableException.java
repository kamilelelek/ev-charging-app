package org.example.evbackend.exception;

public class ChargerNotReservableException extends RuntimeException {

    public ChargerNotReservableException(Long chargerId) {
        super("Charger %d is private and cannot be reserved".formatted(chargerId));
    }
}
