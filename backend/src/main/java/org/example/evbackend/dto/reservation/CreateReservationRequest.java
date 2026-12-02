package org.example.evbackend.dto.reservation;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public record CreateReservationRequest(@NotNull Long chargerId,
                                       @NotNull Instant start,
                                       @NotNull @Min(1) @Max(6) Integer hours) {
}
