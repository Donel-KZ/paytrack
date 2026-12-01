package org.paytrack.com.recurring.service;

import org.paytrack.com.common.exception.ResourceNotFoundException;
import org.paytrack.com.customer.repository.CustomerRepository;
import org.paytrack.com.invoicing.domain.Invoice;
import org.paytrack.com.invoicing.dto.InvoiceResponse;
import org.paytrack.com.invoicing.repository.InvoiceRepository;
import org.paytrack.com.invoicing.service.InvoiceNumberService;
import org.paytrack.com.recurring.domain.RecurringInvoiceTemplate;
import org.paytrack.com.recurring.dto.RecurringTemplateRequest;
import org.paytrack.com.recurring.dto.RecurringTemplateResponse;
import org.paytrack.com.recurring.repository.RecurringInvoiceTemplateRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class RecurringInvoiceService {

    private final RecurringInvoiceTemplateRepository templateRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    private final InvoiceNumberService invoiceNumberService;
    private final Clock clock;

    public RecurringInvoiceService(
            RecurringInvoiceTemplateRepository templateRepository,
            CustomerRepository customerRepository,
            InvoiceRepository invoiceRepository,
            InvoiceNumberService invoiceNumberService,
            Clock clock) {
        this.templateRepository = templateRepository;
        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
        this.invoiceNumberService = invoiceNumberService;
        this.clock = clock;
    }

    public RecurringTemplateResponse createTemplate(UUID organisationId, RecurringTemplateRequest request) {
        validateCustomerBelongsToOrg(organisationId, request.getCustomerId());
        ZoneId zone = parseZoneId(request.getTimezone());

        String seriesKey = (request.getSeriesKey() != null && !request.getSeriesKey().isBlank())
            ? request.getSeriesKey()
            : InvoiceNumberService.DEFAULT_SERIES_KEY;

        RecurringInvoiceTemplate template = new RecurringInvoiceTemplate(
            organisationId,
            request.getCustomerId(),
            seriesKey,
            request.getScheduleDay(),
            zone.getId(),
            request.getSupplierState(),
            request.getPlaceOfSupply(),
            request.getCurrency(),
            request.getDescription(),
            request.getQuantity(),
            request.getUnitPrice(),
            request.getTaxRate(),
            request.getPaymentTermsDays()
        );

        RecurringInvoiceTemplate saved = templateRepository.save(template);
        return RecurringTemplateResponse.fromDomain(saved);
    }

    @Transactional(readOnly = true)
    public List<RecurringTemplateResponse> listTemplates(UUID organisationId) {
        return templateRepository.findAllByOrganisationId(organisationId).stream()
            .map(RecurringTemplateResponse::fromDomain)
            .toList();
    }

    @Transactional(readOnly = true)
    public RecurringTemplateResponse getTemplate(UUID organisationId, UUID templateId) {
        RecurringInvoiceTemplate template = findTemplateForOrg(organisationId, templateId);
        return RecurringTemplateResponse.fromDomain(template);
    }

    public RecurringTemplateResponse updateTemplate(UUID organisationId, UUID templateId, RecurringTemplateRequest request) {
        RecurringInvoiceTemplate template = findTemplateForOrg(organisationId, templateId);
        validateCustomerBelongsToOrg(organisationId, request.getCustomerId());
        ZoneId zone = parseZoneId(request.getTimezone());

        template.setSeriesKey((request.getSeriesKey() != null && !request.getSeriesKey().isBlank())
            ? request.getSeriesKey()
            : InvoiceNumberService.DEFAULT_SERIES_KEY);
        template.setScheduleDay(request.getScheduleDay());
        template.setTimezone(zone.getId());
        template.setSupplierState(request.getSupplierState());
        template.setPlaceOfSupply(request.getPlaceOfSupply());
        template.setCurrency(request.getCurrency());
        template.setDescription(request.getDescription());
        template.setQuantity(request.getQuantity());
        template.setUnitPrice(request.getUnitPrice());
        template.setTaxRate(request.getTaxRate());
        template.setPaymentTermsDays(request.getPaymentTermsDays());

        if (template.isActive()) {
            LocalDate todayInZone = LocalDate.now(clock.withZone(zone));
            template.setNextRunDate(RecurringInvoiceTemplate.initialNextRunDate(todayInZone, template.getScheduleDay()));
        }

        return RecurringTemplateResponse.fromDomain(templateRepository.save(template));
    }

    public void deleteTemplate(UUID organisationId, UUID templateId) {
        if (!templateRepository.existsByIdAndOrganisationId(templateId, organisationId)) {
            throw new ResourceNotFoundException("Recurring template not found with id: " + templateId);
        }
        templateRepository.deleteByIdAndOrganisationId(templateId, organisationId);
    }

    public RecurringTemplateResponse activateTemplate(UUID organisationId, UUID templateId) {
        RecurringInvoiceTemplate template = findTemplateForOrg(organisationId, templateId);
        ZoneId zone = parseZoneId(template.getTimezone());
        LocalDate todayInZone = LocalDate.now(clock.withZone(zone));
        template.activate(todayInZone);
        return RecurringTemplateResponse.fromDomain(templateRepository.save(template));
    }

    public RecurringTemplateResponse deactivateTemplate(UUID organisationId, UUID templateId) {
        RecurringInvoiceTemplate template = findTemplateForOrg(organisationId, templateId);
        template.deactivate();
        return RecurringTemplateResponse.fromDomain(templateRepository.save(template));
    }

    /**
     * Evaluates all active templates against the current clock (in each template's timezone)
     * and issues invoices for any template whose nextRunDate is on or before today.
     */
    public List<InvoiceResponse> processDueTemplates() {
        return processDueTemplatesAt(clock);
    }

    /**
     * Evaluates all active templates against the provided Clock (useful for deterministic testing)
     * and issues invoices for due templates idempotently.
     */
    public List<InvoiceResponse> processDueTemplatesAt(Clock evaluationClock) {
        List<RecurringInvoiceTemplate> activeTemplates = templateRepository.findAllByActiveTrue();
        List<InvoiceResponse> issued = new ArrayList<>();

        for (RecurringInvoiceTemplate template : activeTemplates) {
            ZoneId zone = parseZoneId(template.getTimezone());
            LocalDate todayInZone = ZonedDateTime.ofInstant(evaluationClock.instant(), zone).toLocalDate();

            if (template.getNextRunDate() == null || template.getNextRunDate().isAfter(todayInZone)) {
                continue;
            }

            Invoice generated = issueForScheduledPeriod(template, template.getNextRunDate());
            if (generated != null) {
                issued.add(InvoiceResponse.fromDomain(generated));
            }
        }
        return issued;
    }

    private Invoice issueForScheduledPeriod(RecurringInvoiceTemplate template, LocalDate scheduledDate) {
        YearMonth scheduledPeriod = YearMonth.from(scheduledDate);
        String occurrenceKey = template.getId() + ":" + scheduledPeriod;

        if (invoiceRepository.existsByOrganisationIdAndOccurrenceKey(template.getOrganisationId(), occurrenceKey)) {
            template.markExecutedOn(scheduledDate);
            templateRepository.save(template);
            return null;
        }

        String financialYear = Invoice.financialYearFor(scheduledDate);
        String invoiceNumber = invoiceNumberService.generateNextNumber(
            template.getOrganisationId(),
            financialYear,
            template.getSeriesKey()
        );

        LocalDate dueDate = scheduledDate.plusDays(template.getPaymentTermsDays());

        Invoice invoice = Invoice.createIssued(
            template.getOrganisationId(),
            template.getCustomerId(),
            template.getId(),
            occurrenceKey,
            invoiceNumber,
            financialYear,
            scheduledDate,
            dueDate,
            template.getSupplierState(),
            template.getPlaceOfSupply(),
            template.getCurrency(),
            template.getDescription(),
            template.getQuantity(),
            template.getUnitPrice(),
            template.getTaxRate()
        );

        Invoice savedInvoice = invoiceRepository.saveAndFlush(invoice);
        template.markExecutedOn(scheduledDate);
        templateRepository.save(template);
        return savedInvoice;
    }

    private RecurringInvoiceTemplate findTemplateForOrg(UUID organisationId, UUID templateId) {
        return templateRepository.findByIdAndOrganisationId(templateId, organisationId)
            .orElseThrow(() -> new ResourceNotFoundException("Recurring template not found with id: " + templateId));
    }

    private void validateCustomerBelongsToOrg(UUID organisationId, UUID customerId) {
        if (!customerRepository.existsByIdAndOrganisationId(customerId, organisationId)) {
            throw new ResourceNotFoundException("Customer not found with id: " + customerId);
        }
    }

    private ZoneId parseZoneId(String timezone) {
        try {
            return ZoneId.of(timezone);
        } catch (Exception ex) {
            throw new IllegalArgumentException("Invalid timezone: " + timezone);
        }
    }
}
