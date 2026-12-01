package org.paytrack.com.recurring.domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "recurring_invoice_templates")
public class RecurringInvoiceTemplate {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organisation_id", nullable = false)
    private UUID organisationId;

    @Column(name = "customer_id", nullable = false)
    private UUID customerId;

    @Column(name = "series_key", nullable = false, length = 50)
    private String seriesKey;

    @Column(name = "schedule_day", nullable = false)
    private int scheduleDay;

    @Column(name = "timezone", nullable = false, length = 64)
    private String timezone;

    @Column(name = "supplier_state", nullable = false, length = 100)
    private String supplierState;

    @Column(name = "place_of_supply", nullable = false, length = 100)
    private String placeOfSupply;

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

    @Column(name = "payment_terms_days", nullable = false)
    private int paymentTermsDays;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "next_run_date")
    private LocalDate nextRunDate;

    @Column(name = "last_run_date")
    private LocalDate lastRunDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public RecurringInvoiceTemplate() {
    }

    public RecurringInvoiceTemplate(
            UUID organisationId,
            UUID customerId,
            String seriesKey,
            int scheduleDay,
            String timezone,
            String supplierState,
            String placeOfSupply,
            String currency,
            String description,
            BigDecimal quantity,
            BigDecimal unitPrice,
            BigDecimal taxRate,
            int paymentTermsDays) {
        this.organisationId = organisationId;
        this.customerId = customerId;
        this.seriesKey = seriesKey;
        this.scheduleDay = scheduleDay;
        this.timezone = timezone;
        this.supplierState = supplierState;
        this.placeOfSupply = placeOfSupply;
        this.currency = currency;
        this.description = description;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.taxRate = taxRate;
        this.paymentTermsDays = paymentTermsDays;
        this.active = false;
    }

    /**
     * Computes the clamped scheduled date inside the given YearMonth (handles days 29, 30, 31 safely).
     */
    public static LocalDate scheduledDateForMonth(YearMonth yearMonth, int scheduleDay) {
        int clampedDay = Math.min(scheduleDay, yearMonth.lengthOfMonth());
        return yearMonth.atDay(clampedDay);
    }

    /**
     * Computes the first scheduled run date on or after referenceDate.
     */
    public static LocalDate initialNextRunDate(LocalDate referenceDate, int scheduleDay) {
        YearMonth currentMonth = YearMonth.from(referenceDate);
        LocalDate candidate = scheduledDateForMonth(currentMonth, scheduleDay);
        if (!candidate.isBefore(referenceDate)) {
            return candidate;
        }
        return scheduledDateForMonth(currentMonth.plusMonths(1), scheduleDay);
    }

    /**
     * Advances the next run date to the scheduled day in the following month.
     */
    public void markExecutedOn(LocalDate executionDate) {
        YearMonth period = YearMonth.from(this.nextRunDate != null ? this.nextRunDate : executionDate);
        this.lastRunDate = executionDate;
        this.nextRunDate = scheduledDateForMonth(period.plusMonths(1), this.scheduleDay);
    }

    public void activate(LocalDate referenceDate) {
        this.active = true;
        if (this.nextRunDate == null || this.nextRunDate.isBefore(referenceDate)) {
            this.nextRunDate = initialNextRunDate(referenceDate, this.scheduleDay);
        }
    }

    public void deactivate() {
        this.active = false;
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

    public String getSeriesKey() {
        return seriesKey;
    }

    public void setSeriesKey(String seriesKey) {
        this.seriesKey = seriesKey;
    }

    public int getScheduleDay() {
        return scheduleDay;
    }

    public void setScheduleDay(int scheduleDay) {
        this.scheduleDay = scheduleDay;
    }

    public String getTimezone() {
        return timezone;
    }

    public void setTimezone(String timezone) {
        this.timezone = timezone;
    }

    public String getSupplierState() {
        return supplierState;
    }

    public void setSupplierState(String supplierState) {
        this.supplierState = supplierState;
    }

    public String getPlaceOfSupply() {
        return placeOfSupply;
    }

    public void setPlaceOfSupply(String placeOfSupply) {
        this.placeOfSupply = placeOfSupply;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getTaxRate() {
        return taxRate;
    }

    public void setTaxRate(BigDecimal taxRate) {
        this.taxRate = taxRate;
    }

    public int getPaymentTermsDays() {
        return paymentTermsDays;
    }

    public void setPaymentTermsDays(int paymentTermsDays) {
        this.paymentTermsDays = paymentTermsDays;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDate getNextRunDate() {
        return nextRunDate;
    }

    public void setNextRunDate(LocalDate nextRunDate) {
        this.nextRunDate = nextRunDate;
    }

    public LocalDate getLastRunDate() {
        return lastRunDate;
    }

    public void setLastRunDate(LocalDate lastRunDate) {
        this.lastRunDate = lastRunDate;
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
        RecurringInvoiceTemplate that = (RecurringInvoiceTemplate) o;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
