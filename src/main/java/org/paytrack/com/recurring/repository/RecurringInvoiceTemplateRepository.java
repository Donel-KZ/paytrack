package org.paytrack.com.recurring.repository;

import org.paytrack.com.recurring.domain.RecurringInvoiceTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface RecurringInvoiceTemplateRepository extends JpaRepository<RecurringInvoiceTemplate, UUID> {

    List<RecurringInvoiceTemplate> findAllByOrganisationId(UUID organisationId);

    Optional<RecurringInvoiceTemplate> findByIdAndOrganisationId(UUID id, UUID organisationId);

    List<RecurringInvoiceTemplate> findAllByActiveTrue();

    List<RecurringInvoiceTemplate> findAllByActiveTrueAndNextRunDateLessThanEqual(LocalDate date);

    boolean existsByIdAndOrganisationId(UUID id, UUID organisationId);

    void deleteByIdAndOrganisationId(UUID id, UUID organisationId);
}
