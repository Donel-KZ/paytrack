package org.paytrack.com.tax.service;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GstInvoiceTaxCalculatorTest {

    @Test
    void calculatesCgstAndSgstForSameStateSupply() {

        var result = GstInvoiceTaxCalculator.calculate(
                "Maharashtra",
                "Maharashtra",
                new BigDecimal("1"),
                new BigDecimal("10000"),
                new BigDecimal("18")
        );

        assertEquals(new BigDecimal("10000.00"), result.taxableAmount());
        assertEquals(new BigDecimal("900.00"), result.cgstAmount());
        assertEquals(new BigDecimal("900.00"), result.sgstAmount());
        assertEquals(new BigDecimal("0.00"), result.igstAmount());
        assertEquals(new BigDecimal("1800.00"), result.totalTax());
        assertEquals(new BigDecimal("11800.00"), result.totalAmount());
    }

    @Test
    void calculatesIgstForInterstateSupply() {

        var result = GstInvoiceTaxCalculator.calculate(
                "Maharashtra",
                "Karnataka",
                new BigDecimal("1"),
                new BigDecimal("20000"),
                new BigDecimal("18")
        );

        assertEquals(new BigDecimal("20000.00"), result.taxableAmount());
        assertEquals(new BigDecimal("0.00"), result.cgstAmount());
        assertEquals(new BigDecimal("0.00"), result.sgstAmount());
        assertEquals(new BigDecimal("3600.00"), result.igstAmount());
        assertEquals(new BigDecimal("3600.00"), result.totalTax());
        assertEquals(new BigDecimal("23600.00"), result.totalAmount());
    }

    @Test
    void calculatesFivePercentGstForSameStateSupply() {

        var result = GstInvoiceTaxCalculator.calculate(
                "Telangana",
                "Telangana",
                new BigDecimal("1"),
                new BigDecimal("5000"),
                new BigDecimal("5")
        );

        assertEquals(new BigDecimal("5000.00"), result.taxableAmount());
        assertEquals(new BigDecimal("125.00"), result.cgstAmount());
        assertEquals(new BigDecimal("125.00"), result.sgstAmount());
        assertEquals(new BigDecimal("0.00"), result.igstAmount());
        assertEquals(new BigDecimal("250.00"), result.totalTax());
        assertEquals(new BigDecimal("5250.00"), result.totalAmount());
    }

    @Test
    void rejectsMissingSupplierState() {

        assertThrows(
                IllegalArgumentException.class,
                () -> GstInvoiceTaxCalculator.calculate(
                        null,
                        "Telangana",
                        BigDecimal.ONE,
                        new BigDecimal("1000"),
                        new BigDecimal("18")
                )
        );
    }
}