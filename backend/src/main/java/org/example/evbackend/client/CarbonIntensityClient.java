package org.example.evbackend.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Component
public class CarbonIntensityClient {
    public static final DateTimeFormatter FORMATTER= DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm'Z'");
    private final RestClient restClient;

    public CarbonIntensityClient(@Value("${carbon.intensity.base.url}") String baseUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Accept", "application/json")
                .build();
    }
    public List<GenerationInterval> getEnergyForNextDays (LocalDate from, LocalDate to){
        CarbonIntesityResponse carbonIntesityResponse;
        String fromParam= from.atStartOfDay().format(FORMATTER);
        String toParam= to.atTime(23,30).format(FORMATTER);
        try{
            carbonIntesityResponse= restClient.get()
                    .uri("/generation"+ fromParam+ "/"+ toParam)
                    .retrieve()
                    .body(CarbonIntesityResponse.class);
        }catch (RestClientException e){
            throw new ExternalApiException("Failed to load data from Carbon Intensity API",e);
        }
        if (carbonIntesityResponse== null || carbonIntesityResponse.data()== null){
            throw new ExternalApiException("Carbon Intensity API returned empty response");
        }
        return carbonIntesityResponse.data();
    }
}
