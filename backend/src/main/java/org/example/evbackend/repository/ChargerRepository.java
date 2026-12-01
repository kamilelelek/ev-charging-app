package org.example.evbackend.repository;

import org.example.evbackend.model.chargers.Charger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargerRepository extends JpaRepository<Charger, Long> {
}
