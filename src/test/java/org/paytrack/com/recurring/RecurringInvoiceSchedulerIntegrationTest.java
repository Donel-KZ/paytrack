package org.paytrack.com.recurring;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.paytrack.com.common.exception.ResourceNotFoundException;
import org.paytrack.com.customer.domain.Address;
import org.paytrack.com.customer.domain.Customer;
import org.paytrack.com.customer.repository.CustomerRepository;
import org.paytrack.com.invoicing.domain.Invoice;
import org.paytrack.com.invoicing.domain.InvoiceStatus;
import org.paytrack.com.invoicing.dto.InvoiceResponse;
import org.paytrack.com.invoicing.repository.InvoiceRepository;
import org.paytrack.com.recurring.domain.RecurringInvoiceTemplate;
import org.paytrack.com.recurring.dto.RecurringTemplateRequest;
import org.paytrack.com.recurring.dto.RecurringTemplateResponse;
import org.paytrack.com.recurring.repository.RecurringInvoiceTemplateRepository;
import org.paytrack.com.recurring.service.RecurringInvoiceScheduler;
import org.paytrack.com.recurring.service.RecurringInvoiceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class RecurringInvoiceSchedulerIntegrationTest {

    @Autowired
    private RecurringInvoiceService recurringInvoiceService;

    @Autowired
    private RecurringInvoiceScheduler recurringInvoiceScheduler;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private RecurringInvoiceTemplateRepository templateRepository;

    @Autowired
    private InvoiceRepository invoiceRepository;

    private Customer createCustomer(UUID orgId) {
        Customer customer = new Customer(
            orgId,
            "Acme Retail Pvt Ltd",
            "27ABCDE1234F1Z5",
            new Address("101 MG Road", "Mumbai", "Maharashtra", "400001", "India"),
            new Address("202 Industrial Estate", "Pune", "Maharashtra", "411001", "India")
        );
        return customerRepository.save(customer);
    }

    private RecurringTemplateRequest sampleRequest(UUID customerId, int scheduleDay, String placeOfSupply) {
        RecurringTemplateRequest req = new RecurringTemplateRequest();
        req.setCustomerId(customerId);
        req.setSeriesKey("DEFAULT");
        req.setScheduleDay(scheduleDay);
        req.setTimezone("Asia/Kolkata");
        req.setSupplierState("Maharashtra");
        req.setPlaceOfSupply(placeOfSupply);
        req.setCurrency("INR");
        req.setDescription("Monthly Cloud Retainer");
        req.setQuantity(new BigDecimal("2"));
        req.setUnitPrice(new BigDecimal("1000.00"));
        req.setTaxRate(new BigDecimal("18.00"));
        req.setPaymentTermsDays(30);
        return req;
    }

    private Clock fixedClockAtIst(LocalDate date) {
        Instant instant = date.atTime(9, 0).atZone(ZoneId.of("Asia/Kolkata")).toInstant();
        return Clock.fixed(instant, ZoneId.of("UTC"));
    }

    @Test
    @DisplayName("A monthly template set for a customer issues an invoice automatically on the chosen day and stays idempotent")
    void monthlyTemplateIssuesInvoiceAutomaticallyOnChosenDay() {
        UUID orgId = UUID.randomUUID();
        Customer customer = createCustomer(orgId);

        // Create and activate template for the 15th of each month
        RecurringTemplateResponse created = recurringInvoiceService.createTemplate(
            orgId,
            sampleRequest(customer.getId(), 15, "Maharashtra")
        );
        assertFalse(created.isActive());

        // Set explicit nextRunDate to 2026-12-15 so test is deterministic regardless of system clock
        RecurringInvoiceTemplate entity = templateRepository.findById(created.getId()).orElseThrow();
        entity.setActive(true);
        entity.setNextRunDate(LocalDate.of(2026, 12, 15));
        templateRepository.saveAndFlush(entity);

        // 1. Before the chosen day (2026-12-14): no invoice should be issued
        List<InvoiceResponse> beforeDay = recurringInvoiceService.processDueTemplatesAt(
            fixedClockAtIst(LocalDate.of(2026, 12, 14))
        );
        assertTrue(
            beforeDay.stream().noneMatch(inv -> created.getId().equals(inv.getRecurringTemplateId())),
            "No invoice should be issued before the chosen day"
        );

        // 2. On the chosen day (2026-12-15): invoice is issued automatically
        List<InvoiceResponse> onChosenDay = recurringInvoiceService.processDueTemplatesAt(
            fixedClockAtIst(LocalDate.of(2026, 12, 15))
        );
        List<InvoiceResponse> forTemplate = onChosenDay.stream()
            .filter(inv -> created.getId().equals(inv.getRecurringTemplateId()))
            .toList();
        assertEquals(1, forTemplate.size(), "Exactly one invoice must be issued on the chosen day");

        InvoiceResponse issued = forTemplate.get(0);
        assertEquals(orgId, issued.getOrganisationId());
        assertEquals(customer.getId(), issued.getCustomerId());
        assertEquals(InvoiceStatus.ISSUED, issued.getStatus());
        assertEquals("INV/2026-27/000001", issued.getInvoiceNumber());
        assertEquals("2026-27", issued.getFinancialYear());
        assertEquals(LocalDate.of(2026, 12, 15), issued.getIssueDate());
        assertEquals(LocalDate.of(2027, 1, 14), issued.getDueDate());
        assertEquals(new BigDecimal("2000.00"), issued.getTaxableAmount());
        assertEquals(new BigDecimal("180.00"), issued.getCgstAmount());
        assertEquals(new BigDecimal("180.00"), issued.getSgstAmount());
        assertEquals(new BigDecimal("0.00"), issued.getIgstAmount());
        assertEquals(new BigDecimal("360.00"), issued.getTotalTax());
        assertEquals(new BigDecimal("2360.00"), issued.getTotalAmount());

        // Verify template advanced to next month (2027-01-15)
        RecurringTemplateResponse afterFirstRun = recurringInvoiceService.getTemplate(orgId, created.getId());
        assertEquals(LocalDate.of(2026, 12, 15), afterFirstRun.getLastRunDate());
        assertEquals(LocalDate.of(2027, 1, 15), afterFirstRun.getNextRunDate());

        // 3. Running again on the same day must NOT issue a duplicate invoice
        recurringInvoiceService.processDueTemplatesAt(fixedClockAtIst(LocalDate.of(2026, 12, 15)));
        List<Invoice> persistedForTemplate = invoiceRepository.findAllByOrganisationIdAndRecurringTemplateId(orgId, created.getId());
        assertEquals(1, persistedForTemplate.size(), "Re-running on the same day must not duplicate the invoice");

        // 4. Next month's chosen day (2027-01-15): second invoice is issued with next consecutive number
        List<InvoiceResponse> nextMonthRun = recurringInvoiceService.processDueTemplatesAt(
            fixedClockAtIst(LocalDate.of(2027, 1, 15))
        );
        InvoiceResponse secondInvoice = nextMonthRun.stream()
            .filter(inv -> created.getId().equals(inv.getRecurringTemplateId()))
            .findFirst()
            .orElseThrow();
        assertEquals("INV/2026-27/000002", secondInvoice.getInvoiceNumber());
        assertEquals(LocalDate.of(2027, 1, 15), secondInvoice.getIssueDate());

        RecurringTemplateResponse afterSecondRun = recurringInvoiceService.getTemplate(orgId, created.getId());
        assertEquals(LocalDate.of(2027, 2, 15), afterSecondRun.getNextRunDate());
    }

    @Test
    @DisplayName("Schedule day 31 clamps cleanly to month end in February and April")
    void scheduleDay31ClampsOnShorterMonths() {
        UUID orgId = UUID.randomUUID();
        Customer customer = createCustomer(orgId);

        RecurringTemplateResponse created = recurringInvoiceService.createTemplate(
            orgId,
            sampleRequest(customer.getId(), 31, "Karnataka")
        );

        RecurringInvoiceTemplate entity = templateRepository.findById(created.getId()).orElseThrow();
        entity.activate(LocalDate.of(2027, 2, 1));
        templateRepository.saveAndFlush(entity);

        assertEquals(LocalDate.of(2027, 2, 28), entity.getNextRunDate());

        // Issue on Feb 28 -> IGST (inter-state Maharashtra -> Karnataka) and advance to March 31
        List<InvoiceResponse> febRun = recurringInvoiceService.processDueTemplatesAt(
            fixedClockAtIst(LocalDate.of(2027, 2, 28))
        );
        InvoiceResponse febInvoice = febRun.stream()
            .filter(inv -> created.getId().equals(inv.getRecurringTemplateId()))
            .findFirst()
            .orElseThrow();
        assertEquals(new BigDecimal("360.00"), febInvoice.getIgstAmount());
        assertEquals(new BigDecimal("0.00"), febInvoice.getCgstAmount());

        RecurringTemplateResponse afterFeb = recurringInvoiceService.getTemplate(orgId, created.getId());
        assertEquals(LocalDate.of(2027, 3, 31), afterFeb.getNextRunDate());

        // Issue on March 31 -> advances to April 30
        recurringInvoiceService.processDueTemplatesAt(fixedClockAtIst(LocalDate.of(2027, 3, 31)));
        RecurringTemplateResponse afterMarch = recurringInvoiceService.getTemplate(orgId, created.getId());
        assertEquals(LocalDate.of(2027, 4, 30), afterMarch.getNextRunDate());
    }

    @Test
    @DisplayName("Scheduled runner executes without error when no due templates or with active due template")
    void scheduledJobExecutesDueTemplates() {
        UUID orgId = UUID.randomUUID();
        Customer customer = createCustomer(orgId);

        RecurringTemplateResponse created = recurringInvoiceService.createTemplate(
            orgId,
            sampleRequest(customer.getId(), LocalDate.now().getDayOfMonth(), "Maharashtra")
        );
        recurringInvoiceService.activateTemplate(orgId, created.getId());

        // Trigger the @Scheduled component method directly
        assertDoesNotThrow(() -> recurringInvoiceScheduler.runScheduledRecurringBilling());

        List<Invoice> invoices = invoiceRepository.findAllByOrganisationIdAndRecurringTemplateId(orgId, created.getId());
        assertEquals(1, invoices.size(), "Scheduled job must issue an invoice for a template due today");
    }

    @Test
    @DisplayName("Creating a recurring template for another organisation's customer fails with 404 Not Found")
    void cannotCreateTemplateForCrossTenantCustomer() {
        UUID orgA = UUID.randomUUID();
        UUID orgB = UUID.randomUUID();
        Customer orgACustomer = createCustomer(orgA);

        RecurringTemplateRequest request = sampleRequest(orgACustomer.getId(), 10, "Maharashtra");
        assertThrows(
            ResourceNotFoundException.class,
            () -> recurringInvoiceService.createTemplate(orgB, request)
        );
    }
}
