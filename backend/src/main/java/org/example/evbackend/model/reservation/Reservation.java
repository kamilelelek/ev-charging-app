package org.example.evbackend.model.reservation;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.example.evbackend.exception.ReservationAlreadyCancelledException;
import org.example.evbackend.exception.ReservationAlreadyStartedException;
import org.example.evbackend.model.charger.Charger;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "reservations")
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "charger_id")
    private Charger charger;

    @Column(updatable = false)
    private UUID clientToken;

    private Instant startTime;

    private Instant endTime;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    private ReservationStatus status = ReservationStatus.ACTIVE;

    @Column(insertable = false, updatable = false)
    private Instant createdAt;

    private Instant cancelledAt;

    public void cancel(Instant now) {
        if (status == ReservationStatus.CANCELLED) {
            throw new ReservationAlreadyCancelledException(id);
        }
        if (!now.isBefore(startTime)) {
            throw new ReservationAlreadyStartedException(id, startTime);
        }
        status = ReservationStatus.CANCELLED;
        cancelledAt = now;
    }
}
