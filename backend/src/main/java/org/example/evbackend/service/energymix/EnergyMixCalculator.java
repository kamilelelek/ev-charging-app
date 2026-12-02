package org.example.evbackend.service.energymix;

import org.example.evbackend.client.FuelPercentage;
import org.example.evbackend.client.GenerationInterval;
import org.example.evbackend.model.energymix.CleanEnergySource;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@Component
public class EnergyMixCalculator {

    public Map<String, Double> averageFuelMix(List<GenerationInterval> intervals) {
        Map<String, Double> averageByFuel = new TreeMap<>();
        if (intervals.isEmpty()) {
            return averageByFuel;
        }

        for (GenerationInterval interval : intervals) {
            for (FuelPercentage fuel : interval.generationMix()) {
                averageByFuel.merge(fuel.fuel(), fuel.percentage(), Double::sum);
            }
        }
        averageByFuel.replaceAll((fuel, sum) -> sum / intervals.size());
        return averageByFuel;
    }

    public double averageCleanPercentage(List<GenerationInterval> intervals) {
        return intervals.stream()
                .mapToDouble(this::cleanPercentage)
                .average()
                .orElse(0);
    }

    private double cleanPercentage(GenerationInterval interval) {
        return interval.generationMix().stream()
                .filter(fuel -> CleanEnergySource.isClean(fuel.fuel()))
                .mapToDouble(FuelPercentage::percentage)
                .sum();
    }
}
