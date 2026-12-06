# PayTrack Release Notes

## CR-1 Impact Estimate: Recurring Monthly Invoices

### What changes
- **Database schema (`V2__create_invoices_and_recurring_templates.sql`)**: Add `recurring_invoice_templates` (storing `organisation_id`, `customer_id`, `schedule_day`, `timezone`, line/tax template fields, `active`, `next_run_date`, `last_run_date`) and `invoices` (storing `organisation_id`, `customer_id`, `recurring_template_id`, unique `occurrence_key`, allocated `invoice_number`, `financial_year`, `issue_date`, `due_date`, GST split `cgst_amount`/`sgst_amount`/`igst_amount`, and totals).
- **Domain & scheduling services**:
  - Add `RecurringInvoiceTemplate` and `Invoice` JPA entities with `BigDecimal` line/tax calculations (`HALF_UP` rounding) and Indian financial year calculation.
  - Add `RecurringInvoiceService` and `RecurringInvoiceScheduler` (`@Scheduled` job backed by an injectable `Clock` and template timezone) to automatically issue invoices when `active = true` and the chosen `schedule_day` arrives, allocating gap-free numbers via `InvoiceNumberService`.
  - Enforce idempotency per billing period using an `occurrence_key` (`templateId:YYYY-MM`) and clamp days `29`/`30`/`31` safely on shorter months.
- **API & RBAC security**:
  - Expose `/api/v1/recurring-templates` (create, list, read, update, delete, activate, deactivate) and `/api/v1/invoices` (list, read).
  - Enforce Section 1 least-privilege permissions: `OWNER` and `FINANCE_MANAGER` can manage/activate templates (`C/R/U/D/I`), `ACCOUNTANT` and `READ_ONLY` have read access (`R`), and `COLLECTOR` is denied access to recurring templates.

### Effort
- **Estimated effort**: **2–3 engineering days** (16–24 hours):
  - Schema migration, domain entities, and GST/month-end schedule date logic: ~0.5 day
  - Tenant-scoped CRUD, activation, idempotent scheduled issuer, and Spring Security RBAC rules: ~1 day
  - Automated integration, concurrency/idempotency, and role-permission tests: ~0.5–1 day
  - Deployment verification and demo walkthrough: ~0.5 day

### Risk
- **Duplicate or missed invoice generation**: If the scheduler runs multiple times on the same day or across multiple app instances, a template could double-issue an invoice. *Mitigation*: Persist an idempotent `occurrence_key` (`templateId:YYYY-MM`) with a unique database constraint on `(organisation_id, occurrence_key)` and update `next_run_date` atomically inside `@Transactional`.
- **Month-end schedule days (29, 30, 31) and timezones**: Months like February or April do not have day 30/31, and UTC midnight differs from `Asia/Kolkata`. *Mitigation*: Evaluate due dates in each template's configured `ZoneId` and clamp `schedule_day` to `YearMonth.lengthOfMonth()`.
- **Numbering contention during batch runs**: Multiple templates firing on the 1st of the month hit `number_series` concurrently. *Mitigation*: Reuse `InvoiceNumberService` with `PESSIMISTIC_WRITE` row locking so every scheduled invoice gets a unique, gap-free number.
- **Cross-tenant data leakage**: Creating a template for another organisation's customer or reading another tenant's invoices. *Mitigation*: Validate `customer_id` against `organisation_id` and scope all queries and endpoints by `organisation_id`.

---

## v0.1.0 (Merged Baseline)
- **Customer CRUD**: Tenant-scoped customer endpoints with separate billing/shipping addresses, 15-character GSTIN format validation, and role-based endpoint protection tests.
- **Invoice Number Series**: Flyway migration (`V1__create_number_series_table.sql`), `NumberSeries` entity, and `InvoiceNumberService` with `PESSIMISTIC_WRITE` locking and financial-year reset verified under 20-thread concurrency.
