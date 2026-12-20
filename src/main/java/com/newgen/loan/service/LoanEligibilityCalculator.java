
package com.newgen.loan.service;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

public class LoanEligibilityCalculator {

    private static final MathContext MC = MathContext.DECIMAL128;

    public BigDecimal calculateEMI(
            BigDecimal principal,
            BigDecimal annualRate,
            int months) {

        BigDecimal monthlyRate = annualRate.divide(
                new BigDecimal("1200"), MC);

        BigDecimal power = BigDecimal.ONE
                .add(monthlyRate)
                .pow(months, MC);

        BigDecimal numerator = principal
                .multiply(monthlyRate, MC)
                .multiply(power, MC);

        BigDecimal denominator = power.subtract(BigDecimal.ONE);

        return numerator.divide(
                denominator, 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateFOIR(
            BigDecimal existingObligations,
            BigDecimal emi,
            BigDecimal monthlyIncome) {

        return existingObligations.add(emi)
                .multiply(new BigDecimal("100"))
                .divide(monthlyIncome, 2, RoundingMode.HALF_UP);
    }

    public boolean isFOIREligible(BigDecimal foir) {
        return foir.compareTo(new BigDecimal("50")) <= 0;
    }
}
