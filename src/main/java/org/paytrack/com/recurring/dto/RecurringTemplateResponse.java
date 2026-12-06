package org.paytrack.com.recurring.dto;

import org.paytrack.com.recurring.domain.RecurringInvoiceTemplate;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class RecurringTemplateResponse {

    private UUID id;
    private UUID organisationId;
    private UUID customerId;
    private String seriesKey;
    private int scheduleDay;
    private String timezone;
    private String supplierState;
    private String placeOfSupply;
    private String currency;
    private String description;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal taxRate;
    private int paymentTermsDays;
    private boolean active;
    private LocalDate nextRunDate;
    private LocalDate lastRunDate;

    public RecurringTemplateResponse() {
    }

    public static RecurringTemplateResponse fromDomain(RecurringInvoiceTemplate template) {
        RecurringTemplateResponse res = new RecurringTemplateResponse();
        res.id = template.getId();
        res.organisationId = template.getOrganisationId();
        res.customerId = template.getCustomerId();
        res.seriesKey = template.getSeriesKey();
        res.scheduleDay = template.getScheduleDay();
        res.timezone = template.getTimezone();
        res.supplierState = template.getSupplierState();
        res.placeOfSupply = template.getPlaceOfSupply();
        res.currency = template.getCurrency();
        res.description = template.getDescription();
        res.quantity = template.getQuantity();
        res.unitPrice = template.getUnitPrice();
        res.taxRate = template.getTaxRate();
        res.paymentTermsDays = template.getPaymentTermsDays();
        res.active = template.isActive();
        res.nextRunDate = template.getNextRunDate();
        res.lastRunDate = template.getLastRunDate();
        return res;
    }

    public UUID getId() {
        return id;
    }

    public UUID getOrganisationId() {
        return organisationId;
    }

    public UUID getCustomerId() {
        return customerId;
    }

    public String getSeriesKey() {
        return seriesKey;
    }

    public int getScheduleDay() {
        return scheduleDay;
    }

    public String getTimezone() {
        return timezone;
    }

    public String getSupplierState() {
        return supplierState;
    }

    public String getPlaceOfSupply() {
        return placeOfSupply;
    }

    public String getCurrency() {
        return currency;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public int getPaymentTermsDays() {
        return paymentTermsDays;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDate getNextRunDate() {
        return nextRunDate;
    }

    public LocalDate getLastRunDate() {
        return lastRunDate;
    }
}
