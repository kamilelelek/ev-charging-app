package org.example.evbackend.controller.charger;

import org.example.evbackend.dto.charger.ChargerDto;
import org.example.evbackend.service.charger.ChargerService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/chargers")
public class ChargerController {
    private final ChargerService chargerService;

    public ChargerController(ChargerService chargerService) {
        this.chargerService = chargerService;
    }

    @GetMapping
    public List<ChargerDto> getChargers() {
        return chargerService.getChargers();
    }
}
