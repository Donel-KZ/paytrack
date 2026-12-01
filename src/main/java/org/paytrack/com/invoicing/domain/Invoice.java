package org.paytrack.com.invoicing.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(
    name = "invoices",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uq_invoices_org_number",
            columnNames = {"organisation_id", "financial_year", "invoice_number"}
        ),
        @UniqueConstraint(
            name = "uq_invoices_org_occurrence",
            columnNames = {"organisation_id", "occurrence_key"}
        )
    }
)
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "recurring_template_id")
    private UUID recurringTemplateId;

    @Column(name = "occurrence_key", length = 100)
    private String occurrenceKey;

    @Column(name = "invoice_number", nullable = false, length = 64)
    private String invoiceNumber;

    @Column(name = "financial_year", nullable = false, length = 10)
    private String financialYear;

    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "place_of_supply", nullable = false, length = 100)
    private String placeOfSupply;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private InvoiceStatus status;

    @Column(name = "currency", nullable = false, length = 10)
    private String currency;

    @Column(name = "description", nullable = false, length = 500)
    private String description;

    @Column(name = "quantity", nullable = false, precision = 19, scale = 4)
    private BigDecimal quantity;

    @Column(name = "unit_price", nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "tax_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal taxRate;

    @Column(name = "taxable_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal taxableAmount;

    @Column(name = "cgst_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal cgstAmount;

    @Column(name = "sgst_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal sgstAmount;

    @Column(name = "igst_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal igstAmount;

    @Column(name = "total_tax", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalTax;

    @Column(name = "total_amount", nullable = false, precision = 19, scale = 2)
    private BigDecimal totalAmount;

    @Version
    @Column(name = "version", nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Invoice() {
    }

    /**
     * Computes Indian financial year string (e.g. "2026-27") for an invoice issue date.
     */
    public static String financialYearFor(LocalDate date) {
        int year = date.getYear();
        int fyStart = date.getMonthValue() >= 4 ? year : year - 1;
        int fyEndShort = (fyStart + 1) % 100;
        return String.format("%d-%02d", fyStart, fyEndShort);
    }

    /**
     * Creates an issued invoice with deterministic HALF_UP GST calculation per line.
     */
    public static Invoice createIssued(
            UUID organisationId,
            UUID customerId,
            UUID recurringTemplateId,
            String occurrenceKey,
            String invoiceNumber,
            String financialYear,
            LocalDate issueDate,
            LocalDate dueDate,
            String supplierState,
            String placeOfSupply,
            String currency,
            String description,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal taxRate) {
        Invoice invoice = new Invoice();
        invoice.organisationId = organisationId;
        invoice.customerId = customerId;
        invoice.recurringTemplateId = recurringTemplateId;
        invoice.occurrenceKey = occurrenceKey;
        invoice.invoiceNumber = invoiceNumber;
        invoice.financialYear = financialYear;
        invoice.issueDate = issueDate;
        invoice.dueDate = dueDate;
        invoice.placeOfSupply = placeOfSupply;
        invoice.status = InvoiceStatus.ISSUED;
        invoice.currency = currency;
        invoice.description = description;
        invoice.quantity = quantity;
        invoice.unitPrice = unitPrice;
        invoice.taxRate = taxRate;

        BigDecimal hundred = BigDecimal.valueOf(100);
        BigDecimal two = BigDecimal.valueOf(2);

        BigDecimal taxable = quantity.multiply(unitPrice).setScale(2, RoundingMode.HALF_UP);
        BigDecimal rateFraction = taxRate.divide(hundred, 6, RoundingMode.HALF_UP);

        boolean intraState = supplierState != null && supplierState.trim().equalsIgnoreCase(placeOfSupply.trim());
        BigDecimal cgst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal sgst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        BigDecimal igst = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (intraState) {
            BigDecimal halfRate = rateFraction.divide(two, 6, RoundingMode.HALF_UP);
            cgst = taxable.multiply(halfRate).setScale(2, RoundingMode.HALF_UP);
            sgst = taxable.multiply(halfRate).setScale(2, RoundingMode.HALF_UP);
        } else {
            igst = taxable.multiply(rateFraction).setScale(2, RoundingMode.HALF_UP);
        }

        invoice.taxableAmount = taxable;
        invoice.cgstAmount = cgst;
        invoice.sgstAmount = sgst;
        invoice.igstAmount = igst;
        invoice.totalTax = cgst.add(sgst).add(igst);
        invoice.totalAmount = taxable.add(invoice.totalTax);
        return invoice;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        if (updatedAt == null) {
            updatedAt = now;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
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

    public String getOccurrenceKey() {
        return occurrenceKey;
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

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Invoice invoice = (Invoice) o;
        return Objects.equals(id, invoice.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
