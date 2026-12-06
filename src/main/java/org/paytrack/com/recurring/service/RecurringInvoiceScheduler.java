package org.paytrack.com.recurring.service;

import org.paytrack.com.invoicing.dto.InvoiceResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RecurringInvoiceScheduler {

    private static final Logger log = LoggerFactory.getLogger(RecurringInvoiceScheduler.class);

    private final RecurringInvoiceService recurringInvoiceService;

    public RecurringInvoiceScheduler(RecurringInvoiceService recurringInvoiceService) {
        this.recurringInvoiceService = recurringInvoiceService;
    }

    @Scheduled(cron = "${paytrack.recurring.cron:0 0 * * * *}")
    public void runScheduledRecurringBilling() {
        List<InvoiceResponse> issued = recurringInvoiceService.processDueTemplates();
        if (!issued.isEmpty()) {
            log.info("Issued {} recurring invoice(s) on scheduled run", issued.size());
        }
    }
}
