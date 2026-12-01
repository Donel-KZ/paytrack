package com.paytrack.invoicing.domain.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IssuedInvoiceImmutabilityPolicyTest {

    private final IssuedInvoiceImmutabilityPolicy policy = new IssuedInvoiceImmutabilityPolicy();

    @Test
    void draftInvoiceCanBeUpdated() {
        assertDoesNotThrow(() -> policy.assertEditable("draft"));
    }

    @Test
    void updatingIssuedInvoiceIsRefused() {
        assertThrows(IssuedInvoiceImmutabilityPolicy.InvoiceAlreadyIssuedException.class,
                () -> policy.assertEditable("issued"));
    }

    @Test
    void unknownInvoiceStatusIsRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> policy.assertEditable("cancelled"));
    }
}
