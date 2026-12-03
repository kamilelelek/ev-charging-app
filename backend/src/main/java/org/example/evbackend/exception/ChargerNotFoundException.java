package org.example.evbackend.exception;

public class ChargerNotFoundException extends RuntimeException {

    public ChargerNotFoundException(Long chargerId) {
        super("Charger %d not found".formatted(chargerId));
    }
}
