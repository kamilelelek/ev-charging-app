package org.example.evbackend.controller.energymix;

import org.example.evbackend.exception.InsufficientForecastDataException;
import org.example.evbackend.service.energymix.EnergyMixService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ChargingWindowController.class)
class ChargingWindowControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private EnergyMixService energyMixService;

    @ParameterizedTest
    @ValueSource(strings = {"0", "7", "abc"})
    void rejectsInvalidHoursWithBadRequest(String hours) throws Exception {
        // when & then
        mockMvc.perform(get("/api/charging-window").param("hours", hours))
                .andExpect(status().isBadRequest())
                .andExpect(header().string("Content-Type", containsString("application/problem+json")));

        then(energyMixService).should(never()).getChargingOptimalWindow(anyInt());
    }

    @Test
    void returnsServiceUnavailableWhenForecastIsTooShort() throws Exception {
        // given
        given(energyMixService.getChargingOptimalWindow(6))
                .willThrow(new InsufficientForecastDataException(12, 8));

        // when & then
        mockMvc.perform(get("/api/charging-window").param("hours", "6"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.detail").value("Forecast contains 8 intervals, at least 12 required"));
    }
}
