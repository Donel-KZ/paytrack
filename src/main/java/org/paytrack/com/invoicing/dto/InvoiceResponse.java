package org.paytrack.com.invoicing.dto;

import org.paytrack.com.invoicing.domain.Invoice;
import org.paytrack.com.invoicing.domain.InvoiceStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class InvoiceResponse {

    private UUID id;
    private UUID organisationId;
    private UUID customerId;
    private UUID recurringTemplateId;
    private String invoiceNumber;
    private String financialYear;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private String placeOfSupply;
    private InvoiceStatus status;
    private String currency;
    private String description;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal taxRate;
    private BigDecimal taxableAmount;
    private BigDecimal cgstAmount;
    private BigDecimal sgstAmount;
    private BigDecimal igstAmount;
    private BigDecimal totalTax;
    private BigDecimal totalAmount;

    public InvoiceResponse() {
    }

    public static InvoiceResponse fromDomain(Invoice invoice) {
        InvoiceResponse res = new InvoiceResponse();
        res.id = invoice.getId();
        res.organisationId = invoice.getOrganisationId();
        res.customerId = invoice.getCustomerId();
        res.recurringTemplateId = invoice.getRecurringTemplateId();
        res.invoiceNumber = invoice.getInvoiceNumber();
        res.financialYear = invoice.getFinancialYear();
        res.issueDate = invoice.getIssueDate();
        res.dueDate = invoice.getDueDate();
        res.placeOfSupply = invoice.getPlaceOfSupply();
        res.status = invoice.getStatus();
        res.currency = invoice.getCurrency();
        res.description = invoice.getDescription();
        res.quantity = invoice.getQuantity();
        res.unitPrice = invoice.getUnitPrice();
        res.taxRate = invoice.getTaxRate();
        res.taxableAmount = invoice.getTaxableAmount();
        res.cgstAmount = invoice.getCgstAmount();
        res.sgstAmount = invoice.getSgstAmount();
        res.igstAmount = invoice.getIgstAmount();
        res.totalTax = invoice.getTotalTax();
        res.totalAmount = invoice.getTotalAmount();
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

    public UUID getRecurringTemplateId() {
        return recurringTemplateId;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public String getFinancialYear() {
        return financialYear;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getPlaceOfSupply() {
        return placeOfSupply;
    }

    public InvoiceStatus getStatus() {
        return status;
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

    public BigDecimal getTaxableAmount() {
        return taxableAmount;
    }

    public BigDecimal getCgstAmount() {
        return cgstAmount;
    }

    public BigDecimal getSgstAmount() {
        return sgstAmount;
    }

    public BigDecimal getIgstAmount() {
        return igstAmount;
    }

    public BigDecimal getTotalTax() {
        return totalTax;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }
}
