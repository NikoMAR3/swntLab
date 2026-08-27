package com.ecologistics.carbontracker.service;

import org.springframework.stereotype.Service;

import com.ecologistics.carbontracker.domain.CalculationConstraints;
import com.ecologistics.carbontracker.domain.EmissionEstimate;
import com.ecologistics.carbontracker.domain.EmissionIntensities;
import com.ecologistics.carbontracker.domain.EmissionIntensityCatalog;
import com.ecologistics.carbontracker.domain.TripEmissionCalculator;
import com.ecologistics.carbontracker.domain.TripEmissionInput;
import com.ecologistics.carbontracker.dto.CarbonCalculationRequest;
import com.ecologistics.carbontracker.dto.CarbonCalculationResponse;

@Service
public class CarbonCalculationService {

    private final EmissionIntensityCatalog emissionIntensityCatalog;
    private final TripEmissionCalculator tripEmissionCalculator;

    public CarbonCalculationService(
            EmissionIntensityCatalog emissionIntensityCatalog,
            TripEmissionCalculator tripEmissionCalculator) {
        this.emissionIntensityCatalog = emissionIntensityCatalog;
        this.tripEmissionCalculator = tripEmissionCalculator;
    }

    public CarbonCalculationResponse calculate(CarbonCalculationRequest request) {
        TripEmissionInput input = new TripEmissionInput(
                request.vehicleType(),
                request.cargoWeightTonnes(),
                request.distanceKm(),
                request.efficiencyFactor());
        EmissionIntensities intensities = emissionIntensityCatalog.intensitiesFor(input.vehicleType());
        EmissionEstimate estimate = tripEmissionCalculator.calculate(input, intensities);
        return toResponse(estimate);
    }

    private static CarbonCalculationResponse toResponse(EmissionEstimate estimate) {
        return new CarbonCalculationResponse(
                estimate.estimatedCo2Kg(),
                CalculationConstraints.RESULT_UNIT,
                estimate.vehicleType(),
                estimate.cargoWeightTonnes(),
                estimate.distanceKm(),
                estimate.efficiencyFactor(),
                estimate.intensities().baseKgPerKm(),
                estimate.intensities().cargoKgPerTonneKm());
    }
}
