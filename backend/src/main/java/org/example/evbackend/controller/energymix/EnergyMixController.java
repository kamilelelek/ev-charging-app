package org.example.evbackend.controller.energymix;

import org.example.evbackend.dto.energymix.DailyMixDto;
import org.example.evbackend.service.energymix.EnergyMixService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/energy-mix")
public class EnergyMixController {
    private final EnergyMixService energyMixService;

    public EnergyMixController(EnergyMixService energyMixService) {
        this.energyMixService = energyMixService;
    }

    @GetMapping
    public List<DailyMixDto> getEnergyMix() {
        return energyMixService.getEnergyMix();
    }
}
