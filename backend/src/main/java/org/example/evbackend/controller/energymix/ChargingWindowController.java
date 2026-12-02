package org.example.evbackend.controller.energymix;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.example.evbackend.dto.energymix.ChargingOptimalWindowDto;
import org.example.evbackend.service.energymix.EnergyMixService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/charging-window")
public class ChargingWindowController {
    private final EnergyMixService energyMixService;

    public ChargingWindowController(EnergyMixService energyMixService) {
        this.energyMixService = energyMixService;
    }

    @GetMapping
    public ChargingOptimalWindowDto getOptimalWindow(
            @RequestParam @Min(value = 1, message = "hours must be between 1 and 6")
            @Max(value = 6, message = "hours must be between 1 and 6") int hours) {
        return energyMixService.getChargingOptimalWindow(hours);
    }
}
