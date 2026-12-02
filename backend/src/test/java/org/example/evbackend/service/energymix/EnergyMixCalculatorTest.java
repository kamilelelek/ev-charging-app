package org.example.evbackend.service.energymix;

import org.example.evbackend.client.FuelPercentage;
import org.example.evbackend.client.GenerationInterval;
import org.junit.jupiter.api.Test;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class EnergyMixCalculatorTest {
    private static final OffsetDateTime FROM = OffsetDateTime.parse("2026-12-01T00:00Z");

    private final EnergyMixCalculator calculator = new EnergyMixCalculator();

    @Test
    void averagesEachFuelAcrossIntervals() {
        // given
        List<GenerationInterval> intervals = List.of(
                interval(new FuelPercentage("wind", 40), new FuelPercentage("gas", 60)),
                interval(new FuelPercentage("wind", 20), new FuelPercentage("gas", 80)));

        // when
        Map<String, Double> result = calculator.averageFuelMix(intervals);

        // then
        assertThat(result).containsExactly(
                Map.entry("gas", 70.0),
                Map.entry("wind", 30.0));
    }

    @Test
    void treatsFuelMissingFromIntervalAsZero() {
        // given
        List<GenerationInterval> intervals = List.of(
                interval(new FuelPercentage("solar", 10), new FuelPercentage("gas", 90)),
                interval(new FuelPercentage("gas", 100)));

        // when
        Map<String, Double> result = calculator.averageFuelMix(intervals);

        // then
        assertThat(result).containsEntry("solar", 5.0);
    }

    @Test
    void countsOnlyCleanSourcesInCleanPercentage() {
        // given
        List<GenerationInterval> intervals = List.of(interval(
                new FuelPercentage("biomass", 5),
                new FuelPercentage("nuclear", 15),
                new FuelPercentage("hydro", 2),
                new FuelPercentage("wind", 30),
                new FuelPercentage("solar", 3),
                new FuelPercentage("gas", 35),
                new FuelPercentage("coal", 1),
                new FuelPercentage("imports", 9)));

        // when & then
        assertThat(calculator.averageCleanPercentage(intervals)).isCloseTo(55.0, within(1e-9));
    }

    private static GenerationInterval interval(FuelPercentage... mix) {
        return new GenerationInterval(FROM, FROM.plusMinutes(30), List.of(mix));
    }
}
