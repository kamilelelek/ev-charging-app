package org.example.evbackend.dto;

import java.time.Instant;

public record ChargingOptimalWindowDto(Instant start, Instant end, double cleanEnergyPercentage) {
}
