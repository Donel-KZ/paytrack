package org.paytrack.com.recurring.controller;

import jakarta.validation.Valid;
import org.paytrack.com.recurring.dto.RecurringTemplateRequest;
import org.paytrack.com.recurring.dto.RecurringTemplateResponse;
import org.paytrack.com.recurring.service.RecurringInvoiceService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/recurring-templates")
public class RecurringTemplateController {

    private static final UUID DEFAULT_ORG_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    private final RecurringInvoiceService recurringInvoiceService;

    public RecurringTemplateController(RecurringInvoiceService recurringInvoiceService) {
        this.recurringInvoiceService = recurringInvoiceService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER')")
    public ResponseEntity<RecurringTemplateResponse> createTemplate(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader,
            @Valid @RequestBody RecurringTemplateRequest request) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        RecurringTemplateResponse created = recurringInvoiceService.createTemplate(organisationId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER', 'ACCOUNTANT', 'READ_ONLY')")
    public ResponseEntity<List<RecurringTemplateResponse>> listTemplates(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        return ResponseEntity.ok(recurringInvoiceService.listTemplates(organisationId));
    }

    @GetMapping("/{templateId}")
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER', 'ACCOUNTANT', 'READ_ONLY')")
    public ResponseEntity<RecurringTemplateResponse> getTemplate(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader,
            @PathVariable("templateId") UUID templateId) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        return ResponseEntity.ok(recurringInvoiceService.getTemplate(organisationId, templateId));
    }

    @PutMapping("/{templateId}")
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER')")
    public ResponseEntity<RecurringTemplateResponse> updateTemplate(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader,
            @PathVariable("templateId") UUID templateId,
            @Valid @RequestBody RecurringTemplateRequest request) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        return ResponseEntity.ok(recurringInvoiceService.updateTemplate(organisationId, templateId, request));
    }

    @DeleteMapping("/{templateId}")
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER')")
    public ResponseEntity<Void> deleteTemplate(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader,
            @PathVariable("templateId") UUID templateId) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        recurringInvoiceService.deleteTemplate(organisationId, templateId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{templateId}/activate")
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER')")
    public ResponseEntity<RecurringTemplateResponse> activateTemplate(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader,
            @PathVariable("templateId") UUID templateId) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        return ResponseEntity.ok(recurringInvoiceService.activateTemplate(organisationId, templateId));
    }

    @PostMapping("/{templateId}/deactivate")
    @PreAuthorize("hasAnyRole('OWNER', 'FINANCE_MANAGER')")
    public ResponseEntity<RecurringTemplateResponse> deactivateTemplate(
            @RequestHeader(value = "X-Organisation-Id", required = false) UUID orgHeader,
            @PathVariable("templateId") UUID templateId) {
        UUID organisationId = orgHeader != null ? orgHeader : DEFAULT_ORG_ID;
        return ResponseEntity.ok(recurringInvoiceService.deactivateTemplate(organisationId, templateId));
    }
}
