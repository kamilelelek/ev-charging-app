package org.example.evbackend.service.charger;

import org.example.evbackend.dto.charger.ChargerDto;
import org.example.evbackend.exception.ChargerNotFoundException;
import org.example.evbackend.exception.ChargerNotReservableException;
import org.example.evbackend.mapper.charger.ChargerMapper;
import org.example.evbackend.model.charger.Charger;
import org.example.evbackend.model.charger.ChargerAccess;
import org.example.evbackend.repository.charger.ChargerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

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

    public Charger getCharger(Long chargerId) {
        return chargerRepository.findById(chargerId)
                .orElseThrow(() -> new ChargerNotFoundException(chargerId));
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public Charger lockReservableCharger(Long chargerId) {
        Charger charger = chargerRepository.findByIdForUpdate(chargerId)
                .orElseThrow(() -> new ChargerNotFoundException(chargerId));
        if (charger.getAccessType() != ChargerAccess.PUBLIC) {
            throw new ChargerNotReservableException(chargerId);
        }
        return charger;
    }
}
