package org.example.evbackend.service.energymix;

import org.example.evbackend.client.CarbonIntensityClient;
import org.example.evbackend.client.FuelPercentage;
import org.example.evbackend.client.GenerationInterval;
import org.example.evbackend.dto.energymix.ChargingOptimalWindowDto;
import org.example.evbackend.dto.energymix.DailyMixDto;
import org.example.evbackend.exception.InsufficientForecastDataException;
import org.example.evbackend.mapper.energymix.DailyMixMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class EnergyMixServiceTest {
    private static final ZoneId UK = ZoneId.of("Europe/London");

    @Mock
    private CarbonIntensityClient client;

    @ParameterizedTest(name = "now {0} -> from {1} to {2}")
    @CsvSource({
            "2026-07-15T10:00:00Z, 2026-07-14T23:00:00Z, 2026-07-17T23:00:00Z",
            "2026-12-01T10:00:00Z, 2026-12-01T00:00:00Z, 2026-12-04T00:00:00Z"
    })
    void requestsThreeUkDaysInSummerAndWinterTime(String now, Instant expectedFrom, Instant expectedTo) {
        // given
        EnergyMixService service = serviceAt(now);
        given(client.getEnergyMix(any(), any())).willReturn(List.of());

        // when
        service.getEnergyMix();

        // then
        verify(client).getEnergyMix(expectedFrom, expectedTo);
    }

    @Test
    void usesUkDateRatherThanUtcDateWhenNowIsAfterUkMidnight() {
        // given
        EnergyMixService service = serviceAt("2026-07-15T23:30:00Z");
        given(client.getEnergyMix(any(), any())).willReturn(List.of());

        // when
        service.getEnergyMix();

        // then
        verify(client).getEnergyMix(
                Instant.parse("2026-07-15T23:00:00Z"),
                Instant.parse("2026-07-18T23:00:00Z"));
    }

    @Test
    void groupsIntervalsByUkDate() {
        // given
        EnergyMixService service = serviceAt("2026-07-15T10:00:00Z");
        given(client.getEnergyMix(any(), any())).willReturn(List.of(
                interval("2026-07-15T12:00Z", 40),
                interval("2026-07-15T22:30Z", 60),
                interval("2026-07-15T23:00Z", 80),
                interval("2026-07-17T12:00Z", 20)));

        // when
        List<DailyMixDto> result = service.getEnergyMix();

        // then
        assertThat(result).extracting(DailyMixDto::date).containsExactly(
                LocalDate.parse("2026-07-15"),
                LocalDate.parse("2026-07-16"),
                LocalDate.parse("2026-07-17"));
        assertThat(result).extracting(DailyMixDto::cleanEnergyPercentage).containsExactly(50.0, 80.0, 20.0);
    }

    @Test
    void findsWindowWithHighestCleanEnergy() {
        // given
        EnergyMixService service = serviceAt("2026-12-01T00:00:00Z");
        given(client.getEnergyMix(any(), any())).willReturn(halfHours("2026-12-01T00:00Z",
                10, 20, 70, 90, 30, 10));

        // when
        ChargingOptimalWindowDto result = service.getChargingOptimalWindow(2);

        // then
        assertThat(result.start()).isEqualTo(Instant.parse("2026-12-01T00:30:00Z"));
        assertThat(result.end()).isEqualTo(Instant.parse("2026-12-01T02:30:00Z"));
        assertThat(result.cleanEnergyPercentage()).isEqualTo(52.5);
    }

    @Test
    void skipsIntervalThatAlreadyStarted() {
        // given
        EnergyMixService service = serviceAt("2026-12-01T00:10:00Z");
        given(client.getEnergyMix(any(), any())).willReturn(halfHours("2026-12-01T00:00Z",
                100, 100, 10, 10));

        // when
        ChargingOptimalWindowDto result = service.getChargingOptimalWindow(1);

        // then
        assertThat(result.start()).isEqualTo(Instant.parse("2026-12-01T00:30:00Z"));
        assertThat(result.cleanEnergyPercentage()).isEqualTo(55.0);
    }

    @Test
    void skipsWindowsSpanningGapInData() {
        // given
        EnergyMixService service = serviceAt("2026-12-01T00:00:00Z");
        List<GenerationInterval> intervals = new ArrayList<>(halfHours("2026-12-01T00:00Z", 10, 10, 95));
        intervals.addAll(halfHours("2026-12-01T03:00Z", 95, 20, 20));
        given(client.getEnergyMix(any(), any())).willReturn(intervals);

        // when
        ChargingOptimalWindowDto result = service.getChargingOptimalWindow(1);

        // then
        assertThat(result.start()).isEqualTo(Instant.parse("2026-12-01T03:00:00Z"));
        assertThat(result.cleanEnergyPercentage()).isEqualTo(57.5);
    }

    @Test
    void throwsWhenForecastIsTooShortForWindow() {
        // given
        EnergyMixService service = serviceAt("2026-12-01T00:00:00Z");
        given(client.getEnergyMix(any(), any())).willReturn(halfHours("2026-12-01T00:00Z", 50, 50, 50));

        // when & then
        assertThatThrownBy(() -> service.getChargingOptimalWindow(2))
                .isInstanceOf(InsufficientForecastDataException.class)
                .hasMessage("Forecast contains 3 intervals, at least 4 required");
    }

    private EnergyMixService serviceAt(String now) {
        Clock clock = Clock.fixed(Instant.parse(now), ZoneOffset.UTC);
        return new EnergyMixService(client, new EnergyMixCalculator(), new DailyMixMapper(), clock, UK);
    }

    private static List<GenerationInterval> halfHours(String firstFrom, double... cleanPercentages) {
        OffsetDateTime from = OffsetDateTime.parse(firstFrom);
        List<GenerationInterval> intervals = new ArrayList<>();
        for (double clean : cleanPercentages) {
            intervals.add(interval(from, clean));
            from = from.plusMinutes(30);
        }
        return intervals;
    }

    private static GenerationInterval interval(String from, double cleanPercentage) {
        return interval(OffsetDateTime.parse(from), cleanPercentage);
    }

    private static GenerationInterval interval(OffsetDateTime from, double cleanPercentage) {
        return new GenerationInterval(from, from.plusMinutes(30), List.of(
                new FuelPercentage("wind", cleanPercentage),
                new FuelPercentage("gas", 100 - cleanPercentage)));
    }
}
