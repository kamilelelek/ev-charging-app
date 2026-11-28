package org.example.evbackend.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record FuelPercentage(String fuel,
                             @JsonProperty("perc") double percentage) {
}
