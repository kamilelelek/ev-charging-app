package org.example.evbackend.dto.energymix;

import java.time.Instant;

public record ChargingOptimalWindowDto(Instant start, Instant end, double cleanEnergyPercentage) {
}
