package com.ecologistics.carbontracker.domain;

/**
 * Port for vehicle emission intensities. Implementations may load example or
 * organization-supplied values from configuration.
 */
public interface EmissionIntensityCatalog {

    EmissionIntensities intensitiesFor(VehicleType vehicleType);
}
