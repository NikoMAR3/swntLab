package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Configurable intensities for one vehicle type.
 * Units: baseKgPerKm = kg CO2 / km; cargoKgPerTonneKm = kg CO2 / (t·km).
 * Values are not official EcoLogistics factors unless supplied via configuration.
 */
public record EmissionIntensities(BigDecimal baseKgPerKm, BigDecimal cargoKgPerTonneKm) {

    public EmissionIntensities {
        Objects.requireNonNull(baseKgPerKm, "baseKgPerKm is required");
        Objects.requireNonNull(cargoKgPerTonneKm, "cargoKgPerTonneKm is required");
        if (baseKgPerKm.signum() < 0) {
            throw new IllegalArgumentException("baseKgPerKm must be greater than or equal to zero");
        }
        if (cargoKgPerTonneKm.signum() < 0) {
            throw new IllegalArgumentException("cargoKgPerTonneKm must be greater than or equal to zero");
        }
    }
}
