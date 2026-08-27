package com.ecologistics.carbontracker.config;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;

import com.ecologistics.carbontracker.domain.VehicleType;

/**
 * Example intensities used when EcoLogistics does not supply official factors.
 * Override these values in application configuration; they are not certified emission factors.
 */
@ConfigurationProperties(prefix = "carbon-tracker")
public class EmissionIntensityProperties {

    private Map<VehicleType, IntensityValues> intensities = new EnumMap<>(VehicleType.class);

    public Map<VehicleType, IntensityValues> getIntensities() {
        return intensities;
    }

    public void setIntensities(Map<VehicleType, IntensityValues> intensities) {
        this.intensities = intensities;
    }

    public static class IntensityValues {

        private BigDecimal baseKgPerKm;
        private BigDecimal cargoKgPerTonneKm;

        public BigDecimal getBaseKgPerKm() {
            return baseKgPerKm;
        }

        public void setBaseKgPerKm(BigDecimal baseKgPerKm) {
            this.baseKgPerKm = baseKgPerKm;
        }

        public BigDecimal getCargoKgPerTonneKm() {
            return cargoKgPerTonneKm;
        }

        public void setCargoKgPerTonneKm(BigDecimal cargoKgPerTonneKm) {
            this.cargoKgPerTonneKm = cargoKgPerTonneKm;
        }
    }
}
