package org.example.evbackend.dto;

import java.time.LocalDateTime;

public record ChargingOptimalWindow(LocalDateTime start, LocalDateTime end, double percentageOfCleanEnergy) {
}
