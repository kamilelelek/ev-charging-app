package org.example.evbackend.dto;

import org.example.evbackend.client.FuelPercentage;

import java.time.LocalDate;
import java.util.List;

public record DailyMixDto(LocalDate date,
                          List<FuelPercentage> averageFuelMix,
                          double percentage) {
}
