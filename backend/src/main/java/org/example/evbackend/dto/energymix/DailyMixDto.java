package org.example.evbackend.dto.energymix;

import java.time.LocalDate;
import java.util.List;

public record DailyMixDto(LocalDate date,
                          List<FuelShareDto> averageFuelMix,
                          double cleanEnergyPercentage) {
}
