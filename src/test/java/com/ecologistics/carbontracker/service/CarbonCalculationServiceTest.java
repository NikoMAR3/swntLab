package com.ecologistics.carbontracker.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.ecologistics.carbontracker.domain.EmissionIntensities;
import com.ecologistics.carbontracker.domain.EmissionIntensityCatalog;
import com.ecologistics.carbontracker.domain.TripEmissionCalculator;
import com.ecologistics.carbontracker.domain.VehicleType;
import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;

@ExtendWith(MockitoExtension.class)
class CarbonCalculationServiceTest {

    @Mock
    private EmissionIntensityCatalog emissionIntensityCatalog;

    private CarbonCalculationService carbonCalculationService;

    @BeforeEach
    void setUp() {
        carbonCalculationService = new CarbonCalculationService(
                emissionIntensityCatalog,
                new TripEmissionCalculator());
    }

    @Test
    void orchestratesCatalogLookupAndCalculation() {
        when(emissionIntensityCatalog.intensitiesFor(VehicleType.DIESEL))
                .thenReturn(new EmissionIntensities(new BigDecimal("0.70"), new BigDecimal("0.062")));

        CarbonCalculationRequest request = new CarbonCalculationRequest(
                VehicleType.DIESEL,
                new BigDecimal("10"),
                new BigDecimal("100"),
                new BigDecimal("1"));

        CarbonCalculationResponse response = carbonCalculationService.calculate(request);

        assertEquals(new BigDecimal("132.000"), response.estimatedCo2Kg());
        assertEquals("kg CO2", response.unit());
        assertEquals(VehicleType.DIESEL, response.vehicleType());
        assertEquals(new BigDecimal("0.70"), response.baseIntensityKgPerKm());
        assertEquals(new BigDecimal("0.062"), response.cargoIntensityKgPerTonneKm());
        verify(emissionIntensityCatalog).intensitiesFor(VehicleType.DIESEL);
    }

    @Test
    void usesElectricIntensitiesFromCatalog() {
        when(emissionIntensityCatalog.intensitiesFor(VehicleType.ELECTRICO))
                .thenReturn(new EmissionIntensities(new BigDecimal("0.08"), new BigDecimal("0.010")));

        CarbonCalculationResponse response = carbonCalculationService.calculate(new CarbonCalculationRequest(
                VehicleType.ELECTRICO,
                new BigDecimal("10"),
                new BigDecimal("100"),
                new BigDecimal("1")));

        assertEquals(new BigDecimal("18.000"), response.estimatedCo2Kg());
        verify(emissionIntensityCatalog).intensitiesFor(any());
    }
}
