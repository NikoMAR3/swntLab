package com.ecologistics.carbontracker.dto;

import java.math.BigDecimal;

import com.ecologistics.carbontracker.domain.VehicleType;

public record CarbonCalculationResponse(
        BigDecimal estimatedCo2Kg,
        String unit,
        VehicleType vehicleType,
        BigDecimal cargoWeightTonnes,
        BigDecimal distanceKm,
        BigDecimal efficiencyFactor,
        BigDecimal baseIntensityKgPerKm,
        BigDecimal cargoIntensityKgPerTonneKm
) {
}
