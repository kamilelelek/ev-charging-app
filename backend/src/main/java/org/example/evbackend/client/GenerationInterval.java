package org.example.evbackend.client;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.OffsetDateTime;
import java.util.List;

public record GenerationInterval(OffsetDateTime from,
                                 OffsetDateTime to,
                                 @JsonProperty("generationmix")List<FuelPercentage> generationMix) {
}
