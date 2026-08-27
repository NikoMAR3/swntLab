package com.ecologistics.carbontracker.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class TripEmissionCalculatorTest {

    private TripEmissionCalculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new TripEmissionCalculator();
    }

    @Test
    void calculatesDieselTripWithReferenceEfficiency() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.DIESEL, "10", "100", "1"),
                dieselIntensities());

        assertEquals(new BigDecimal("132.000"), estimate.estimatedCo2Kg());
        assertEquals(VehicleType.DIESEL, estimate.vehicleType());
    }

    @Test
    void halvesEmissionsWhenEfficiencyFactorIsTwo() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.DIESEL, "10", "100", "2"),
                dieselIntensities());

        assertEquals(new BigDecimal("66.000"), estimate.estimatedCo2Kg());
    }

    @Test
    void usesOnlyBaseIntensityWhenCargoIsZero() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.DIESEL, "0", "100", "1"),
                dieselIntensities());

        assertEquals(new BigDecimal("70.000"), estimate.estimatedCo2Kg());
    }

    @Test
    void calculatesElectricTrip() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.ELECTRICO, "10", "100", "1"),
                new EmissionIntensities(new BigDecimal("0.08"), new BigDecimal("0.010")));

        assertEquals(new BigDecimal("18.000"), estimate.estimatedCo2Kg());
    }

    @Test
    void calculatesHybridTrip() {
        EmissionEstimate estimate = calculator.calculate(
                input(VehicleType.HIBRIDO, "10", "100", "1"),
                new EmissionIntensities(new BigDecimal("0.45"), new BigDecimal("0.040")));

        assertEquals(new BigDecimal("85.000"), estimate.estimatedCo2Kg());
    }

    @ParameterizedTest
    @EnumSource(VehicleType.class)
    void scalesLinearlyWithDistance(VehicleType vehicleType) {
        EmissionIntensities intensities = new EmissionIntensities(new BigDecimal("0.50"), new BigDecimal("0.020"));
        EmissionEstimate shortTrip = calculator.calculate(input(vehicleType, "5", "50", "1"), intensities);
        EmissionEstimate longTrip = calculator.calculate(input(vehicleType, "5", "100", "1"), intensities);

        assertEquals(0, longTrip.estimatedCo2Kg().compareTo(shortTrip.estimatedCo2Kg().multiply(new BigDecimal("2"))));
    }

    @Test
    void rejectsNonPositiveDistanceOnInput() {
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "1", "0", "1"));
    }

    @Test
    void rejectsNegativeCargoOnInput() {
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "-1", "10", "1"));
    }

    @Test
    void rejectsEfficiencyOutsideEstablishedRange() {
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "1", "10", "0"));
        assertThrows(IllegalArgumentException.class,
                () -> input(VehicleType.DIESEL, "1", "10", "10.1"));
    }

    private static TripEmissionInput input(
            VehicleType vehicleType,
            String cargo,
            String distance,
            String efficiency) {
        return new TripEmissionInput(
                vehicleType,
                new BigDecimal(cargo),
                new BigDecimal(distance),
                new BigDecimal(efficiency));
    }

    private static EmissionIntensities dieselIntensities() {
        return new EmissionIntensities(new BigDecimal("0.70"), new BigDecimal("0.062"));
    }
}
