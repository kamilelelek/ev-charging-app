package org.example.evbackend.dto.reservation;

import org.example.evbackend.model.reservation.ReservationStatus;

import java.time.Instant;

public record ReservationDto(Long id,
                             Long chargerId,
                             Instant start,
                             Instant end,
                             ReservationStatus status) {
}
