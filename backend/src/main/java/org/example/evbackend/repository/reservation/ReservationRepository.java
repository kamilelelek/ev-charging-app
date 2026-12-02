package org.example.evbackend.repository.reservation;

import org.example.evbackend.model.reservation.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Optional<Reservation> findByIdAndClientToken(Long id, UUID clientToken);

    List<Reservation> findByClientTokenOrderByStartTime(UUID clientToken);

    @Query("""
            SELECT r FROM Reservation r
            WHERE r.charger.id = :chargerId
              AND r.status = org.example.evbackend.model.reservation.ReservationStatus.ACTIVE
              AND r.startTime < :to
              AND r.endTime > :from
            ORDER BY r.startTime
            """)
    List<Reservation> findActiveInRange(@Param("chargerId") Long chargerId,
                                        @Param("from") Instant from,
                                        @Param("to") Instant to);

    @Query("""
            SELECT COUNT(r) > 0 FROM Reservation r
            WHERE r.charger.id = :chargerId
              AND r.status = org.example.evbackend.model.reservation.ReservationStatus.ACTIVE
              AND r.startTime < :end
              AND r.endTime > :start
            """)
    boolean existsActiveOverlap(@Param("chargerId") Long chargerId,
                                @Param("start") Instant start,
                                @Param("end") Instant end);
}
