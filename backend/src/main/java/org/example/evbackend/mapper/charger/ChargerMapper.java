package org.example.evbackend.mapper.charger;

import org.example.evbackend.dto.charger.ChargerDto;
import org.example.evbackend.model.charger.Charger;
import org.springframework.stereotype.Component;

@Component
public class ChargerMapper {

    public ChargerDto toChargerDto(Charger charger) {
        return new ChargerDto(
                charger.getId(),
                charger.getName(),
                charger.getCity(),
                charger.getRegion(),
                charger.getLatitude(),
                charger.getLongitude(),
                charger.getConnectorType(),
                charger.getCurrentType(),
                charger.getPowerKw(),
                charger.getAccessType()
        );
    }
}
