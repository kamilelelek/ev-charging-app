package org.example.evbackend.mapper.reservation;

import org.example.evbackend.dto.reservation.ReservationDto;
import org.example.evbackend.model.reservation.Reservation;
import org.springframework.stereotype.Component;

@Component
public class ReservationMapper {

    public ReservationDto toReservationDto(Reservation reservation) {
        return new ReservationDto(
                reservation.getId(),
                reservation.getCharger().getId(),
                reservation.getStartTime(),
                reservation.getEndTime(),
                reservation.getStatus()
        );
    }
}
