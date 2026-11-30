package org.example.evbackend.client;

import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class CarbonIntensityClient {
    private static final DateTimeFormatter API_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mmX")
            .withZone(ZoneOffset.UTC);

    private final RestClient restClient;

    public CarbonIntensityClient(RestClient.Builder restClientBuilder, CarbonIntensityProperties properties) {
        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();
        requestFactory.setConnectTimeout(properties.connectTimeout());
        requestFactory.setReadTimeout(properties.readTimeout());

        this.restClient = restClientBuilder
                .baseUrl(properties.baseUrl())
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .requestFactory(requestFactory)
                .build();
    }

    public List<GenerationInterval> getEnergyMix(Instant from, Instant to) {
        // URI template variables would encode ':' as %3A, which the API rejects
        String path = "/generation/" + API_FORMAT.format(from) + "/" + API_FORMAT.format(to);
        CarbonIntensityResponse response;
        try {
            response = restClient.get()
                    .uri(path)
                    .retrieve()
                    .body(CarbonIntensityResponse.class);
        } catch (RestClientException e) {
            throw new ExternalApiException("Failed to load data from Carbon Intensity API", e);
        }

        if (response == null || response.data() == null) {
            throw new ExternalApiException("Carbon Intensity API returned empty response");
        }
        return response.data();
    }
}
