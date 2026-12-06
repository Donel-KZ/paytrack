package org.paytrack.com.tax.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public final class GstInvoiceTaxCalculator {

private static final BigDecimal HUNDRED = new BigDecimal("100");
private static final BigDecimal TWO_HUNDRED = new BigDecimal("200");
private static final BigDecimal ZERO = new BigDecimal("0.00");

private GstInvoiceTaxCalculator() {
}

public static TaxResult calculate(
        String supplierState,
        String placeOfSupply,
        BigDecimal quantity,
        BigDecimal unitPrice,
        BigDecimal taxRate) {

    if (supplierState == null || supplierState.isBlank()) {
        throw new IllegalArgumentException("Supplier state is required");
    }

    if (placeOfSupply == null || placeOfSupply.isBlank()) {
        throw new IllegalArgumentException("Place of supply is required");
    }

    Objects.requireNonNull(quantity, "Quantity is required");
    Objects.requireNonNull(unitPrice, "Unit price is required");
    Objects.requireNonNull(taxRate, "Tax rate is required");

    if (quantity.signum() <= 0) {
        throw new IllegalArgumentException("Quantity must be positive");
    }

    if (unitPrice.signum() < 0) {
        throw new IllegalArgumentException("Unit price cannot be negative");
    }

    if (taxRate.signum() < 0 || taxRate.compareTo(HUNDRED) > 0) {
        throw new IllegalArgumentException("Tax rate must be between 0 and 100");
    }

    BigDecimal taxableAmount = quantity.multiply(unitPrice)
            .setScale(2, RoundingMode.HALF_UP);

    BigDecimal cgst = ZERO;
    BigDecimal sgst = ZERO;
    BigDecimal igst = ZERO;

    boolean sameState = supplierState.trim()
            .equalsIgnoreCase(placeOfSupply.trim());

    if (sameState) {
        cgst = taxableAmount.multiply(taxRate)
                .divide(TWO_HUNDRED, 2, RoundingMode.HALF_UP);

        sgst = taxableAmount.multiply(taxRate)
                .divide(TWO_HUNDRED, 2, RoundingMode.HALF_UP);
    } else {
        igst = taxableAmount.multiply(taxRate)
                .divide(HUNDRED, 2, RoundingMode.HALF_UP);
    }

    BigDecimal totalTax = cgst.add(sgst).add(igst);
    BigDecimal totalAmount = taxableAmount.add(totalTax);

    return new TaxResult(
            taxableAmount,
            cgst,
            sgst,
            igst,
            totalTax,
            totalAmount
    );
}

public record TaxResult(
        BigDecimal taxableAmount,
        BigDecimal cgstAmount,
        BigDecimal sgstAmount,
        BigDecimal igstAmount,
        BigDecimal totalTax,
        BigDecimal totalAmount
) {
}

}