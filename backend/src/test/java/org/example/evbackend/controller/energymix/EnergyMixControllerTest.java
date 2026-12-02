package org.example.evbackend.controller.energymix;

import org.example.evbackend.client.ExternalApiException;
import org.example.evbackend.service.energymix.EnergyMixService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(EnergyMixController.class)
class EnergyMixControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnergyMixService energyMixService;

    @Test
    void returnsBadGatewayWhenExternalApiFails() throws Exception {
        // given
        given(energyMixService.getEnergyMix())
                .willThrow(new ExternalApiException("Failed to load data from Carbon Intensity API"));

        // when & then
        mockMvc.perform(get("/api/energy-mix"))
                .andExpect(status().isBadGateway())
                .andExpect(header().string("Content-Type", containsString("application/problem+json")))
                .andExpect(jsonPath("$.detail").value("Failed to load data from Carbon Intensity API"));
    }

    @Test
    void hidesDetailsOfUnexpectedErrors() throws Exception {
        // given
        given(energyMixService.getEnergyMix()).willThrow(new IllegalStateException("db password is wrong"));

        // when & then
        mockMvc.perform(get("/api/energy-mix"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Unexpected server error"));
    }

    @Test
    void rejectsUnknownOrigin() throws Exception {
        // when & then
        mockMvc.perform(get("/api/energy-mix").header("Origin", "https://evil.example"))
                .andExpect(status().isForbidden());
    }
}
