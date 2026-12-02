package org.example.evbackend.repository.charger;

import jakarta.persistence.LockModeType;
import org.example.evbackend.model.charger.Charger;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ChargerRepository extends JpaRepository<Charger, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Charger c WHERE c.id = :id")
    Optional<Charger> findByIdForUpdate(@Param("id") Long id);
}
