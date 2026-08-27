package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;

public record EmissionEstimate(
        VehicleType vehicleType,
        BigDecimal cargoWeightTonnes,
        BigDecimal distanceKm,
        BigDecimal efficiencyFactor,
        EmissionIntensities intensities,
        BigDecimal estimatedCo2Kg
) {
}
