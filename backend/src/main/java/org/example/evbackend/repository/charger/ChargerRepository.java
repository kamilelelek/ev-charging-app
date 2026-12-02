package org.example.evbackend.repository.charger;

import org.example.evbackend.model.charger.Charger;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ChargerRepository extends JpaRepository<Charger, Long> {
}
