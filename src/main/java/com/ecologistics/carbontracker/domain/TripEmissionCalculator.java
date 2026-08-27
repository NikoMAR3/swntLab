package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;

/**
 * Applies the trip emission formula defined in the technical analysis:
 * E = distanceKm * (I_base + I_cargo * cargoTonnes) / efficiencyFactor
 */
public class TripEmissionCalculator {

    public EmissionEstimate calculate(TripEmissionInput input, EmissionIntensities intensities) {
        BigDecimal cargoContribution = intensities.cargoKgPerTonneKm()
                .multiply(input.cargoWeightTonnes(), CalculationConstraints.CALCULATION_MATH_CONTEXT);
        BigDecimal intensityPerKilometre = intensities.baseKgPerKm()
                .add(cargoContribution, CalculationConstraints.CALCULATION_MATH_CONTEXT);
        BigDecimal unroundedEstimate = input.distanceKm()
                .multiply(intensityPerKilometre, CalculationConstraints.CALCULATION_MATH_CONTEXT)
                .divide(input.efficiencyFactor(), CalculationConstraints.CALCULATION_MATH_CONTEXT);
        BigDecimal estimatedCo2Kg = unroundedEstimate.setScale(
                CalculationConstraints.RESULT_DECIMAL_SCALE,
                CalculationConstraints.RESULT_ROUNDING_MODE);

        return new EmissionEstimate(
                input.vehicleType(),
                input.cargoWeightTonnes(),
                input.distanceKm(),
                input.efficiencyFactor(),
                intensities,
                estimatedCo2Kg);
    }
}
