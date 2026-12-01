package com.paytrack.invoicing.domain.service;

/**
 * Central guard for operations that change invoice financial content.
 * Issued invoices are corrected through credit notes, never edited in place.
 */
public final class IssuedInvoiceImmutabilityPolicy {

    public void assertEditable(String status) {
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Invoice status is required");
        }
        return switch (status) {
            case "draft" -> { }
            case "issued" -> throw new InvoiceAlreadyIssuedException();
            default -> throw new IllegalArgumentException("Unsupported invoice status: " + status);
        };
    }

    public static final class InvoiceAlreadyIssuedException extends RuntimeException {
        public InvoiceAlreadyIssuedException() {
            super("Issued invoices are immutable. Create a credit note to make corrections.");
        }
    }
}
