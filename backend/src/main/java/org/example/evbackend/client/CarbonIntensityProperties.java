package org.example.evbackend.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties(prefix = "carbon-intensity")
public record CarbonIntensityProperties(String baseUrl,
                                        Duration connectTimeout,
                                        Duration readTimeout) {
}
