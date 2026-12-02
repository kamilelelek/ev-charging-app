package org.example.evbackend.service.energymix;

import org.example.evbackend.client.CarbonIntensityClient;
import org.example.evbackend.client.GenerationInterval;
import org.example.evbackend.dto.energymix.ChargingOptimalWindowDto;
import org.example.evbackend.dto.energymix.DailyMixDto;
import org.example.evbackend.exception.InsufficientForecastDataException;
import org.example.evbackend.mapper.energymix.DailyMixMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

@Service
public class EnergyMixService {
    private static final int INTERVALS_PER_HOUR = 2;

    private final CarbonIntensityClient carbonIntensityClient;
    private final EnergyMixCalculator energyMixCalculator;
    private final DailyMixMapper dailyMixMapper;
    private final Clock clock;
    private final ZoneId zone;

    public EnergyMixService(CarbonIntensityClient carbonIntensityClient,
                            EnergyMixCalculator energyMixCalculator,
                            DailyMixMapper dailyMixMapper,
                            Clock clock,
                            @Value("${app.time-zone}") ZoneId zone) {
        this.carbonIntensityClient = carbonIntensityClient;
        this.energyMixCalculator = energyMixCalculator;
        this.dailyMixMapper = dailyMixMapper;
        this.clock = clock;
        this.zone = zone;
    }

    public List<DailyMixDto> getEnergyMix() {
        LocalDate today = today();
        Map<LocalDate, List<GenerationInterval>> byDate = fetchDays(today, today.plusDays(2)).stream()
                .collect(Collectors.groupingBy(this::ukDate, TreeMap::new, Collectors.toList()));

        return byDate.entrySet().stream()
                .map(e -> dailyMixMapper.toDailyMixDto(
                        e.getKey(),
                        energyMixCalculator.averageFuelMix(e.getValue()),
                        energyMixCalculator.averageCleanPercentage(e.getValue())))
                .toList();
    }

    public ChargingOptimalWindowDto getChargingOptimalWindow(int hours) {
        int windowSize = hours * INTERVALS_PER_HOUR;
        Duration windowLength = Duration.ofHours(hours);
        Instant now = clock.instant();
        LocalDate today = today();

        List<GenerationInterval> intervals = fetchDays(today, today.plusDays(1)).stream()
                .filter(interval -> !interval.from().toInstant().isBefore(now))
                .toList();

        int bestStart = -1;
        double bestAverage = -1;
        for (int i = 0; i + windowSize <= intervals.size(); i++) {
            List<GenerationInterval> window = intervals.subList(i, i + windowSize);
            if (!isContinuous(window, windowLength)) {
                continue;
            }
            double average = energyMixCalculator.averageCleanPercentage(window);
            if (average > bestAverage) {
                bestAverage = average;
                bestStart = i;
            }
        }

        if (bestStart < 0) {
            throw new InsufficientForecastDataException(windowSize, intervals.size());
        }

        Instant start = intervals.get(bestStart).from().toInstant();
        Instant end = intervals.get(bestStart + windowSize - 1).to().toInstant();
        return new ChargingOptimalWindowDto(start, end, bestAverage);
    }

    private boolean isContinuous(List<GenerationInterval> window, Duration expectedLength) {
        Instant start = window.getFirst().from().toInstant();
        Instant end = window.getLast().to().toInstant();
        return Duration.between(start, end).equals(expectedLength);
    }

    private List<GenerationInterval> fetchDays(LocalDate from, LocalDate to) {
        Instant start = from.atStartOfDay(zone).toInstant();
        Instant end = to.plusDays(1).atStartOfDay(zone).toInstant();

        return carbonIntensityClient.getEnergyMix(start, end).stream()
                .filter(interval -> {
                    LocalDate date = ukDate(interval);
                    return !date.isBefore(from) && !date.isAfter(to);
                })
                .toList();
    }

    private LocalDate today() {
        return LocalDate.now(clock.withZone(zone));
    }

    private LocalDate ukDate(GenerationInterval interval) {
        return interval.from().atZoneSameInstant(zone).toLocalDate();
    }
}
