package com.ecologistics.carbontracker.config;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

import org.springframework.stereotype.Component;

import com.ecologistics.carbontracker.domain.EmissionIntensities;
import com.ecologistics.carbontracker.domain.EmissionIntensityCatalog;
import com.ecologistics.carbontracker.domain.VehicleType;

@Component
public class ConfigurableEmissionIntensityCatalog implements EmissionIntensityCatalog {

    private final Map<VehicleType, EmissionIntensities> intensitiesByVehicleType;

    public ConfigurableEmissionIntensityCatalog(EmissionIntensityProperties properties) {
        this.intensitiesByVehicleType = toDomainMap(properties);
    }

    @Override
    public EmissionIntensities intensitiesFor(VehicleType vehicleType) {
        EmissionIntensities intensities = intensitiesByVehicleType.get(vehicleType);
        if (intensities == null) {
            throw new IllegalStateException("No emission intensities configured for vehicle type " + vehicleType);
        }
        return intensities;
    }

    private static Map<VehicleType, EmissionIntensities> toDomainMap(EmissionIntensityProperties properties) {
        Map<VehicleType, EmissionIntensities> mapped = new EnumMap<>(VehicleType.class);
        properties.getIntensities().forEach((vehicleType, values) -> {
            Objects.requireNonNull(values.getBaseKgPerKm(), "baseKgPerKm is required for " + vehicleType);
            Objects.requireNonNull(values.getCargoKgPerTonneKm(), "cargoKgPerTonneKm is required for " + vehicleType);
            mapped.put(vehicleType, new EmissionIntensities(values.getBaseKgPerKm(), values.getCargoKgPerTonneKm()));
        });
        return Map.copyOf(mapped);
    }
}
