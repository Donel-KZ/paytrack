package org.paytrack.com.invoicing.controller;

import org.paytrack.com.invoicing.dto.InvoiceResponse;
import org.paytrack.com.invoicing.service.InvoiceService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController {

    private static final UUID DEFAULT_ORG_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER', 'ACCOUNTANT', 'COLLECTOR', 'READ_ONLY')")
    public ResponseEntity<List<InvoiceResponse>> listInvoices(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        return ResponseEntity.ok(invoiceService.listInvoices(organisationId));
    }

    @GetMapping("/{invoiceId}")
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER', 'ACCOUNTANT', 'COLLECTOR', 'READ_ONLY')")
    public ResponseEntity<InvoiceResponse> getInvoice(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader,
            @PathVariable("invoiceId") UUID invoiceId) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        return ResponseEntity.ok(invoiceService.getInvoice(organisationId, invoiceId));
    }
}
