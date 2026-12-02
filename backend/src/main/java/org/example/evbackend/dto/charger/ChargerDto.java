package org.example.evbackend.dto.charger;

import org.example.evbackend.model.charger.ChargerAccess;
import org.example.evbackend.model.charger.ConnectorType;
import org.example.evbackend.model.charger.CurrentType;
import org.example.evbackend.model.charger.Region;

import java.math.BigDecimal;

public record ChargerDto(Long id,
                         String name,
                         String city,
                         Region region,
                         double latitude,
                         double longitude,
                         ConnectorType connectorType,
                         CurrentType currentType,
                         BigDecimal powerKw,
                         ChargerAccess access) {
}
