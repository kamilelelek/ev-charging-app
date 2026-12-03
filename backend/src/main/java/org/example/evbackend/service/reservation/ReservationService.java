package org.example.evbackend.service.reservation;

import org.example.evbackend.dto.reservation.CreateReservationRequest;
import org.example.evbackend.dto.reservation.ReservationDto;
import org.example.evbackend.exception.InvalidDateRangeException;
import org.example.evbackend.exception.ReservationConflictException;
import org.example.evbackend.exception.ReservationInPastException;
import org.example.evbackend.exception.ReservationNotFoundException;
import org.example.evbackend.exception.ReservationNotOnFullHourException;
import org.example.evbackend.exception.ReservationTooFarAheadException;
import org.example.evbackend.mapper.reservation.ReservationMapper;
import org.example.evbackend.model.charger.Charger;
import org.example.evbackend.model.reservation.Reservation;
import org.example.evbackend.repository.reservation.ReservationRepository;
import org.example.evbackend.service.charger.ChargerService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class ReservationService {
    private static final Duration MAX_CALENDAR_RANGE = Duration.ofDays(31);

    private final ReservationRepository reservationRepository;
    private final ChargerService chargerService;
    private final ReservationMapper reservationMapper;
    private final Clock clock;
    private final ZoneId zone;
    private final int maxDaysAhead;

    public ReservationService(ReservationRepository reservationRepository,
                              ChargerService chargerService,
                              ReservationMapper reservationMapper,
                              Clock clock,
                              @Value("${app.time-zone}") ZoneId zone,
                              @Value("${app.reservation.max-days-ahead}") int maxDaysAhead) {
        this.reservationRepository = reservationRepository;
        this.chargerService = chargerService;
        this.reservationMapper = reservationMapper;
        this.clock = clock;
        this.zone = zone;
        this.maxDaysAhead = maxDaysAhead;
    }

    @Transactional
    public ReservationDto createReservation(CreateReservationRequest request, UUID clientToken) {
        Instant start = request.start();
        Instant end = start.plus(request.hours(), ChronoUnit.HOURS);
        validateStart(start);

        Charger charger = chargerService.lockReservableCharger(request.chargerId());
        if (reservationRepository.existsActiveOverlap(charger.getId(), start, end)) {
            throw new ReservationConflictException(charger.getId(), start, end);
        }

        Reservation reservation = Reservation.builder()
                .charger(charger)
                .clientToken(clientToken)
                .startTime(start)
                .endTime(end)
                .build();

        return reservationMapper.toReservationDto(reservationRepository.save(reservation));
    }

    @Transactional
    public ReservationDto cancelReservation(Long reservationId, UUID clientToken) {
        Reservation reservation = reservationRepository.findByIdAndClientToken(reservationId, clientToken)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId));
        reservation.cancel(clock.instant());
        return reservationMapper.toReservationDto(reservation);
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> getClientReservations(UUID clientToken) {
        return reservationRepository.findByClientTokenOrderByStartTime(clientToken).stream()
                .map(reservationMapper::toReservationDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ReservationDto> getReservations(Long chargerId, Instant from, Instant to) {
        if (!from.isBefore(to) || Duration.between(from, to).compareTo(MAX_CALENDAR_RANGE) > 0) {
            throw new InvalidDateRangeException(from, to, MAX_CALENDAR_RANGE);
        }
        chargerService.getCharger(chargerId);

        return reservationRepository.findActiveInRange(chargerId, from, to).stream()
                .map(reservationMapper::toReservationDto)
                .toList();
    }

    private void validateStart(Instant start) {
        if (!start.truncatedTo(ChronoUnit.HOURS).equals(start)) {
            throw new ReservationNotOnFullHourException(start);
        }
        Instant now = clock.instant();
        if (start.isBefore(now)) {
            throw new ReservationInPastException(start, now);
        }
        LocalDate latestDay = LocalDate.ofInstant(now, zone).plusDays(maxDaysAhead);
        if (LocalDate.ofInstant(start, zone).isAfter(latestDay)) {
            throw new ReservationTooFarAheadException(start, latestDay);
        }
    }
}
