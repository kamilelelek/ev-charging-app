package org.example.evbackend.controller.reservation;

import jakarta.validation.Valid;
import org.example.evbackend.dto.reservation.CreateReservationRequest;
import org.example.evbackend.dto.reservation.ReservationDto;
import org.example.evbackend.service.reservation.ReservationService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {
    public static final String CLIENT_TOKEN_HEADER = "X-Client-Token";

    private final ReservationService reservationService;

    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationDto createReservation(@RequestHeader(CLIENT_TOKEN_HEADER) UUID clientToken,
                                            @Valid @RequestBody CreateReservationRequest request) {
        return reservationService.createReservation(request, clientToken);
    }

    @GetMapping
    public List<ReservationDto> getReservations(@RequestParam Long chargerId,
                                                @RequestParam Instant from,
                                                @RequestParam Instant to) {
        return reservationService.getReservations(chargerId, from, to);
    }

    @GetMapping("/mine")
    public List<ReservationDto> getClientReservations(@RequestHeader(CLIENT_TOKEN_HEADER) UUID clientToken) {
        return reservationService.getClientReservations(clientToken);
    }

    @PostMapping("/{id}/cancel")
    public ReservationDto cancelReservation(@RequestHeader(CLIENT_TOKEN_HEADER) UUID clientToken,
                                            @PathVariable Long id) {
        return reservationService.cancelReservation(id, clientToken);
    }
}
