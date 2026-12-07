# PayTrack – Invoicing and Recurring Invoice API

PayTrack is a Java Spring Boot backend developed for the LogicVeda Java Full Stack Phase 1 project. It provides customer management, invoice retrieval, GST calculations, invoice numbering and recurring invoice template management.

## Technology Stack

- Java 17
- Spring Boot 4.0.9
- Gradle
- Spring Security with HTTP Basic authentication
- Spring Data JPA
- PostgreSQL 16
- H2 database for local development and tests
- Redis 7
- Docker and Docker Compose
- JUnit and Testcontainers

## Implemented Features

### Customer Management
- Create customers.
- Retrieve individual customers.
- List customers.
- Update customer details.
- Delete customers.
- Validate customer request data.
- Maintain separate billing and shipping addresses.

### Invoice Functionality
- Retrieve invoices.
- Retrieve individual invoices.
- Calculate GST using CGST and SGST for intra-state transactions.
- Calculate IGST for inter-state transactions.
- Use BigDecimal for monetary calculations.
- Allocate invoice numbers through a database-backed number series.

### Recurring Invoice Management
- Create recurring invoice templates.
- List and retrieve templates.
- Update and delete templates.
- Activate and deactivate templates.
- Generate recurring invoices through a scheduled process.
- Prevent duplicate recurring invoice generation for the same billing period.
- Handle month-end scheduling.
- Use configured template timezones.

## API Endpoints

Base URL: `/api/v1`

### Customers

| Method | Endpoint | Description |
|---|---|---|
| POST | `/customers` | Create a customer |
| GET | `/customers` | List customers |
| GET | `/customers/{id}` | Retrieve a customer |
| PUT | `/customers/{id}` | Update a customer |
| DELETE | `/customers/{id}` | Delete a customer |

### Invoices

| Method | Endpoint | Description |
|---|---|---|
| GET | `/invoices` | List invoices |
| GET | `/invoices/{invoiceId}` | Retrieve an invoice |

### Recurring Templates

| Method | Endpoint | Description |
|---|---|---|
| POST | `/recurring-templates` | Create a recurring template |
| GET | `/recurring-templates` | List templates |
| GET | `/recurring-templates/{templateId}` | Retrieve a template |
| PUT | `/recurring-templates/{templateId}` | Update a template |
| DELETE | `/recurring-templates/{templateId}` | Delete a template |
| POST | `/recurring-templates/{templateId}/activate` | Activate a template |
| POST | `/recurring-templates/{templateId}/deactivate` | Deactivate a template |

## Authentication and Roles

The API uses Spring Security HTTP Basic authentication.

The configured usernames and roles are:

| Username | Role |
|---|---|
| owner | OWNER |
| finance | FINANCE_MANAGER |
| accountant | ACCOUNTANT |
| collector | COLLECTOR |
| readonly | READ_ONLY |

Passwords must be supplied through environment variables:

- `PAYTRACK_OWNER_PASSWORD`
- `PAYTRACK_FINANCE_PASSWORD`
- `PAYTRACK_ACCOUNTANT_PASSWORD`
- `PAYTRACK_COLLECTOR_PASSWORD`
- `PAYTRACK_READONLY_PASSWORD`

All five passwords must be configured before the application starts.

Never commit real passwords or production credentials to this repository.

## Local Setup

### Prerequisites

- Java 17 or later
- Git
- Docker Desktop (for PostgreSQL and Redis infrastructure)

### 1. Clone the repository

```bash
git clone https://github.com/Donel-KZ/paytrack.git
cd paytrack
```

### 2. Configure environment variables

For Git Bash, set development passwords:

```bash
export PAYTRACK_OWNER_PASSWORD="your-local-owner-password"
export PAYTRACK_FINANCE_PASSWORD="your-local-finance-password"
export PAYTRACK_ACCOUNTANT_PASSWORD="your-local-accountant-password"
export PAYTRACK_COLLECTOR_PASSWORD="your-local-collector-password"
export PAYTRACK_READONLY_PASSWORD="your-local-readonly-password"
```

Use development-only credentials.

### 3. Run the application

```bash
./gradlew bootRun
```

By default, the application uses an in-memory H2 database for standalone local development.

The application runs on:

```text
http://localhost:8080
```

### 4. Start PostgreSQL and Redis infrastructure (optional)

Copy the environment template:

```bash
cp .env.example .env
```

Start the infrastructure:

```bash
docker compose up -d
```

Check container status:

```bash
docker compose ps
```

Stop the infrastructure:

```bash
docker compose down
```

Note: Starting PostgreSQL and Redis does not automatically switch the application from its default H2 configuration. Configure the datasource environment variables when using PostgreSQL.

## Running Tests

Execute the automated test suite:

```bash
./gradlew clean test
```

The test suite includes coverage for:

- Customer validation.
- Customer address separation.
- Customer endpoint security.
- GST calculations.
- Invoice-number concurrency.
- Recurring template endpoint security.
- Recurring invoice scheduling and integration.

Test results are generated under:

```text
build/reports/tests/test/index.html
```

## Deployment

The backend has been deployed on Render.

API base URL:

https://paytrack-api-a6zr.onrender.com

The deployed API uses HTTP Basic authentication. Use authorised credentials configured for the deployment.

## Project Structure

```text
src/
├── main/
│   ├── java/org/paytrack/com/
│   │   ├── customer/
│   │   │   ├── controller/
│   │   │   ├── dto/
│   │   │   ├── domain/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── invoicing/
│   │   │   ├── controller/
│   │   │   ├── domain/
│   │   │   ├── dto/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── recurring/
│   │   │   ├── controller/
│   │   │   ├── domain/
│   │   │   ├── repository/
│   │   │   └── service/
│   │   ├── security/
│   │   └── tax/
│   └── resources/
│       └── application.properties
└── test/
    ├── java/
    └── resources/
```

## Documentation

- `docs/design.md` – Technical design and architecture decisions.
- `docs/release-notes.md` – Recurring invoice change request and impact estimate.

## Security and Development Notes

- Keep credentials outside source control.
- Use environment variables for deployed configuration.
- Do not expose production passwords in documentation or demonstration recordings.
- Use database transactions and locking for invoice number allocation.
- Use BigDecimal for monetary calculations.

## Project Status

This repository contains the backend implementation. It does not currently include a complete graphical frontend.

Features such as payment recording, credit notes, invoice PDF generation and the client-specific academic-term and early-payment discount requirements should not be considered completed unless implemented and verified separately.