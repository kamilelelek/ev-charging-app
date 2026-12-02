package org.example.evbackend.model.energymix;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

public enum CleanEnergySource {
    BIOMASS("biomass"),
    NUCLEAR("nuclear"),
    HYDRO("hydro"),
    WIND("wind"),
    SOLAR("solar");

    private static final Set<String> FUEL_NAMES = Arrays.stream(values())
            .map(CleanEnergySource::getFuelName)
            .collect(Collectors.toSet());

    private final String fuelName;

    CleanEnergySource(String fuelName) {
        this.fuelName = fuelName;
    }

    public String getFuelName() {
        return fuelName;
    }

    public static boolean isClean(String fuelName) {
        return FUEL_NAMES.contains(fuelName);
    }
}
