package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;
import java.util.Objects;

public record TripEmissionInput(
        VehicleType vehicleType,
        BigDecimal cargoWeightTonnes,
        BigDecimal distanceKm,
        BigDecimal efficiencyFactor
) {

    public TripEmissionInput {
        Objects.requireNonNull(vehicleType, "vehicleType is required");
        Objects.requireNonNull(cargoWeightTonnes, "cargoWeightTonnes is required");
        Objects.requireNonNull(distanceKm, "distanceKm is required");
        Objects.requireNonNull(efficiencyFactor, "efficiencyFactor is required");
        DomainInvariants.requireNonNegative(cargoWeightTonnes, "cargoWeightTonnes");
        DomainInvariants.requireStrictlyPositive(distanceKm, "distanceKm");
        DomainInvariants.requireEfficiencyInRange(efficiencyFactor);
    }
}
