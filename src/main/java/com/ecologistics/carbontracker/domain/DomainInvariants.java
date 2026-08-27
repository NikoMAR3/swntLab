package com.ecologistics.carbontracker.domain;

import java.math.BigDecimal;

final class DomainInvariants {

    private DomainInvariants() {
    }

    static void requireNonNegative(BigDecimal value, String fieldName) {
        if (value.signum() < 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than or equal to zero");
        }
    }

    static void requireStrictlyPositive(BigDecimal value, String fieldName) {
        if (value.signum() <= 0) {
            throw new IllegalArgumentException(fieldName + " must be greater than zero");
        }
    }

    static void requireEfficiencyInRange(BigDecimal efficiencyFactor) {
        if (efficiencyFactor.compareTo(CalculationConstraints.MIN_EFFICIENCY_EXCLUSIVE) <= 0
                || efficiencyFactor.compareTo(CalculationConstraints.MAX_EFFICIENCY) > 0) {
            throw new IllegalArgumentException(
                    "efficiencyFactor must be greater than "
                            + CalculationConstraints.MIN_EFFICIENCY_FACTOR_EXCLUSIVE
                            + " and less than or equal to "
                            + CalculationConstraints.MAX_EFFICIENCY_FACTOR);
        }
    }
}
