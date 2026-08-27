package com.ecologistics.carbontracker.dto;

import java.math.BigDecimal;

import com.ecologistics.carbontracker.domain.CalculationConstraints;
import com.ecologistics.carbontracker.domain.VehicleType;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CarbonCalculationRequest(
        @NotNull(message = "vehicleType is required")
        VehicleType vehicleType,

        @NotNull(message = "cargoWeightTonnes is required")
        @DecimalMin(value = CalculationConstraints.MIN_CARGO_WEIGHT_TONNES, inclusive = true,
                message = "cargoWeightTonnes must be greater than or equal to "
                        + CalculationConstraints.MIN_CARGO_WEIGHT_TONNES)
        BigDecimal cargoWeightTonnes,

        @NotNull(message = "distanceKm is required")
        @DecimalMin(value = CalculationConstraints.MIN_DISTANCE_KM_EXCLUSIVE, inclusive = false,
                message = "distanceKm must be greater than " + CalculationConstraints.MIN_DISTANCE_KM_EXCLUSIVE)
        BigDecimal distanceKm,

        @NotNull(message = "efficiencyFactor is required")
        @DecimalMin(value = CalculationConstraints.MIN_EFFICIENCY_FACTOR_EXCLUSIVE, inclusive = false,
                message = "efficiencyFactor must be greater than "
                        + CalculationConstraints.MIN_EFFICIENCY_FACTOR_EXCLUSIVE)
        @DecimalMax(value = CalculationConstraints.MAX_EFFICIENCY_FACTOR, inclusive = true,
                message = "efficiencyFactor must be less than or equal to "
                        + CalculationConstraints.MAX_EFFICIENCY_FACTOR)
        BigDecimal efficiencyFactor
) {
}
