
package com.newgen.loan;

import junit.framework.TestCase;
import com.newgen.loan.service.LoanEligibilityCalculator;
import java.math.BigDecimal;

public class AppTest extends TestCase {

    private LoanEligibilityCalculator calculator;

    @Override
    protected void setUp() {
        calculator = new LoanEligibilityCalculator();
    }

    // Test 1: EMI calculation
    public void testEMICalculation() {

        BigDecimal emi = calculator.calculateEMI(
                new BigDecimal("100000"),
                new BigDecimal("12"),
                12
        );

        assertEquals(
                8884.88,
                emi.doubleValue(),
                0.01
        );
    }

    // Test 2: FOIR calculation
    public void testFOIRCalculation() {

        BigDecimal foir = calculator.calculateFOIR(
                new BigDecimal("5000"),
                new BigDecimal("8000"),
                new BigDecimal("30000")
        );

        assertEquals(
                43.33,
                foir.doubleValue(),
                0.01
        );
    }

    // Test 3: FOIR within 50% is eligible
    public void testFOIRWithinLimit() {

        assertTrue(
                calculator.isFOIREligible(
                        new BigDecimal("50")
                )
        );
    }

    // Test 4: FOIR above 50% is not eligible
    public void testFOIRAboveLimit() {

        assertFalse(
                calculator.isFOIREligible(
                        new BigDecimal("55")
                )
        );
    }
    // Test 5: FOIR below 50%
public void testFOIRBelowLimit() {

    assertTrue(
            calculator.isFOIREligible(
                    new BigDecimal("35")
            )
    );
}

// Test 6: FOIR significantly above 50%
public void testHighFOIRNotEligible() {

    assertFalse(
            calculator.isFOIREligible(
                    new BigDecimal("75")
            )
    );
}
// Test 7: Zero monthly income should not be accepted
public void testZeroIncomeThrowsException() {

    try {
        calculator.calculateFOIR(
                new BigDecimal("5000"),
                new BigDecimal("8000"),
                BigDecimal.ZERO
        );

        fail("Expected ArithmeticException for zero income");

    } catch (ArithmeticException expected) {
        assertTrue(true);
    }
}
}
