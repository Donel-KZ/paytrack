package org.paytrack.com.invoicing.service;

import org.paytrack.com.common.exception.ResourceNotFoundException;
import org.paytrack.com.invoicing.domain.Invoice;
import org.paytrack.com.invoicing.dto.InvoiceResponse;
import org.paytrack.com.invoicing.repository.InvoiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public List<InvoiceResponse> listInvoices(UUID organisationId) {
        return invoiceRepository.findAllByOrganisationIdOrderByIssueDateDescCreatedAtDesc(organisationId).stream()
            .map(InvoiceResponse::fromDomain)
            .toList();
    }

    public InvoiceResponse getInvoice(UUID organisationId, UUID invoiceId) {
        Invoice invoice = invoiceRepository.findByIdAndOrganisationId(invoiceId, organisationId)
            .orElseThrow(() -> new ResourceNotFoundException("Invoice not found with id: " + invoiceId));
        return InvoiceResponse.fromDomain(invoice);
    }
}
