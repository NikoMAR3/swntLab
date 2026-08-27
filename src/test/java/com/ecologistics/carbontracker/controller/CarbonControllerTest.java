package com.ecologistics.carbontracker.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.ecologistics.carbontracker.domain.VehicleType;
import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;
import com.ecologistics.carbontracker.service.CarbonCalculationService;

@WebMvcTest(CarbonController.class)
class CarbonControllerTest {

    private static final String EMISSIONS_PATH = "/api/v1/trips/emissions";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CarbonCalculationService carbonCalculationService;

    @Test
    void returnsCalculatedEmissionsForValidRequest() throws Exception {
        when(carbonCalculationService.calculate(any(CarbonCalculationRequest.class)))
                .thenReturn(new CarbonCalculationResponse(
                        new BigDecimal("132.000"),
                        "kg CO2",
                        VehicleType.DIESEL,
                        new BigDecimal("10"),
                        new BigDecimal("100"),
                        new BigDecimal("1"),
                        new BigDecimal("0.70"),
                        new BigDecimal("0.062")));

        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "DIESEL",
                                  "cargoWeightTonnes": 10,
                                  "distanceKm": 100,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estimatedCo2Kg").value(132.000))
                .andExpect(jsonPath("$.unit").value("kg CO2"))
                .andExpect(jsonPath("$.vehicleType").value("DIESEL"));
    }

    @Test
    void returnsBadRequestWhenRequiredFieldsAreMissing() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verify(carbonCalculationService, never()).calculate(any());
    }

    @Test
    void returnsBadRequestForNegativeCargo() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "DIESEL",
                                  "cargoWeightTonnes": -1,
                                  "distanceKm": 100,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isBadRequest());

        verify(carbonCalculationService, never()).calculate(any());
    }

    @Test
    void returnsBadRequestForZeroDistance() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "HIBRIDO",
                                  "cargoWeightTonnes": 2,
                                  "distanceKm": 0,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsBadRequestForInvalidVehicleType() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "GASOLINA",
                                  "cargoWeightTonnes": 2,
                                  "distanceKm": 50,
                                  "efficiencyFactor": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Invalid vehicleType. Allowed values: ELECTRICO, DIESEL, HIBRIDO"));
    }

    @Test
    void returnsBadRequestWhenEfficiencyFactorExceedsRange() throws Exception {
        mockMvc.perform(post(EMISSIONS_PATH)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "vehicleType": "ELECTRICO",
                                  "cargoWeightTonnes": 2,
                                  "distanceKm": 50,
                                  "efficiencyFactor": 10.1
                                }
                                """))
                .andExpect(status().isBadRequest());
    }
}
