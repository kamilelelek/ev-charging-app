package org.example.evbackend.service.charger;

import org.example.evbackend.dto.charger.ChargerDto;
import org.example.evbackend.mapper.charger.ChargerMapper;
import org.example.evbackend.repository.charger.ChargerRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChargerService {
    private final ChargerRepository chargerRepository;
    private final ChargerMapper chargerMapper;

    public ChargerService(ChargerRepository chargerRepository, ChargerMapper chargerMapper) {
        this.chargerRepository = chargerRepository;
        this.chargerMapper = chargerMapper;
    }

    public List<ChargerDto> getChargers() {
        return chargerRepository.findAll().stream()
                .map(chargerMapper::toChargerDto)
                .toList();
    }
}
