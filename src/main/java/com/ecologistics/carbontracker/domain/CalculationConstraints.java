package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/**
 * Named constraints and numeric policy for the emission calculation.
 * Bean Validation annotations require compile-time constant strings.
 */
public final class CalculationConstraints {

    public static final String MIN_CARGO_WEIGHT_TONNES = "0.0";
    public static final String MIN_DISTANCE_KM_EXCLUSIVE = "0.0";
    public static final String MIN_EFFICIENCY_FACTOR_EXCLUSIVE = "0.0";
    public static final String MAX_EFFICIENCY_FACTOR = "10.0";

    public static final BigDecimal MIN_CARGO_WEIGHT = new BigDecimal(MIN_CARGO_WEIGHT_TONNES);
    public static final BigDecimal MIN_DISTANCE_EXCLUSIVE = new BigDecimal(MIN_DISTANCE_KM_EXCLUSIVE);
    public static final BigDecimal MIN_EFFICIENCY_EXCLUSIVE = new BigDecimal(MIN_EFFICIENCY_FACTOR_EXCLUSIVE);
    public static final BigDecimal MAX_EFFICIENCY = new BigDecimal(MAX_EFFICIENCY_FACTOR);

    public static final int RESULT_DECIMAL_SCALE = 3;
    public static final RoundingMode RESULT_ROUNDING_MODE = RoundingMode.HALF_UP;
    public static final MathContext CALCULATION_MATH_CONTEXT = MathContext.DECIMAL64;

    public static final String RESULT_UNIT = "kg CO2";

    private CalculationConstraints() {
    }
}
