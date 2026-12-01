package org.paytrack.com.invoicing.repository;

import org.paytrack.com.invoicing.domain.Invoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, UUID> {

    List<Invoice> findAllByOrganisationIdOrderByIssueDateDescCreatedAtDesc(UUID organisationId);

    Optional<Invoice> findByIdAndOrganisationId(UUID id, UUID organisationId);

    List<Invoice> findAllByOrganisationIdAndRecurringTemplateId(UUID organisationId, UUID recurringTemplateId);

    boolean existsByOrganisationIdAndOccurrenceKey(UUID organisationId, String occurrenceKey);
}
