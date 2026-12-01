-- Flyway migration: create invoices and recurring_invoice_templates tables for CR-1
CREATE TABLE IF NOT EXISTS recurring_invoice_templates (
    id UUID PRIMARY KEY,
    organisation_id UUID NOT NULL,
    customer_id UUID NOT NULL,
    series_key VARCHAR(50) NOT NULL DEFAULT 'DEFAULT',
    schedule_day INT NOT NULL,
    timezone VARCHAR(64) NOT NULL DEFAULT 'Asia/Kolkata',
    supplier_state VARCHAR(100) NOT NULL,
    place_of_supply VARCHAR(100) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    description VARCHAR(500) NOT NULL,
    quantity NUMERIC(19, 4) NOT NULL,
    unit_price NUMERIC(19, 2) NOT NULL,
    tax_rate NUMERIC(5, 2) NOT NULL,
    payment_terms_days INT NOT NULL DEFAULT 30,
    active BOOLEAN NOT NULL DEFAULT FALSE,
    next_run_date DATE,
    last_run_date DATE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_recurring_schedule_day CHECK (schedule_day BETWEEN 1 AND 31)
);

CREATE INDEX IF NOT EXISTS idx_recurring_templates_org_due
ON recurring_invoice_templates (organisation_id, active, next_run_date);

CREATE INDEX IF NOT EXISTS idx_recurring_templates_due
ON recurring_invoice_templates (active, next_run_date);

CREATE TABLE IF NOT EXISTS invoices (
    id UUID PRIMARY KEY,
    organisation_id UUID NOT NULL,
    customer_id UUID NOT NULL,
    recurring_template_id UUID,
    occurrence_key VARCHAR(100),
    invoice_number VARCHAR(64) NOT NULL,
    financial_year VARCHAR(10) NOT NULL,
    issue_date DATE NOT NULL,
    due_date DATE NOT NULL,
    place_of_supply VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    description VARCHAR(500) NOT NULL,
    quantity NUMERIC(19, 4) NOT NULL,
    unit_price NUMERIC(19, 2) NOT NULL,
    tax_rate NUMERIC(5, 2) NOT NULL,
    taxable_amount NUMERIC(19, 2) NOT NULL,
    cgst_amount NUMERIC(19, 2) NOT NULL,
    sgst_amount NUMERIC(19, 2) NOT NULL,
    igst_amount NUMERIC(19, 2) NOT NULL,
    total_tax NUMERIC(19, 2) NOT NULL,
    total_amount NUMERIC(19, 2) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_invoices_org_number UNIQUE (organisation_id, financial_year, invoice_number),
    CONSTRAINT uq_invoices_org_occurrence UNIQUE (organisation_id, occurrence_key)
);

CREATE INDEX IF NOT EXISTS idx_invoices_org_customer
ON invoices (organisation_id, customer_id);

CREATE INDEX IF NOT EXISTS idx_invoices_org_template
ON invoices (organisation_id, recurring_template_id);
