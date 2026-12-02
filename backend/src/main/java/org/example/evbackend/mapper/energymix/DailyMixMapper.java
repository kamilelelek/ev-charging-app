package org.example.evbackend.mapper.energymix;

import org.example.evbackend.dto.energymix.DailyMixDto;
import org.example.evbackend.dto.energymix.FuelShareDto;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Component
public class DailyMixMapper {

    public DailyMixDto toDailyMixDto(LocalDate date, Map<String, Double> averageFuelMix, double cleanEnergyPercentage) {
        List<FuelShareDto> fuelShares = averageFuelMix.entrySet().stream()
                .map(entry -> new FuelShareDto(entry.getKey(), entry.getValue()))
                .toList();

        return new DailyMixDto(date, fuelShares, cleanEnergyPercentage);
    }
}
