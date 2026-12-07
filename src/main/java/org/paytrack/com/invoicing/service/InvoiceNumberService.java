package org.paytrack.com.invoicing.service;

import org.paytrack.com.invoicing.domain.NumberSeries;
import org.paytrack.com.invoicing.repository.NumberSeriesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.UUID;
import java.util.concurrent.locks.ReentrantLock;

@Service
public class InvoiceNumberService {

    public static final String DEFAULT_SERIES_KEY = "DEFAULT";
    public static final String DEFAULT_PREFIX = "INV/";
    public static final int DEFAULT_PADDING = 6;

    private final NumberSeriesRepository numberSeriesRepository;
    private final InvoiceNumberTransactionService transactionService;

    private final ReentrantLock generationLock = new ReentrantLock(true);

    public InvoiceNumberService(
            NumberSeriesRepository numberSeriesRepository,
            InvoiceNumberTransactionService transactionService) {
        this.numberSeriesRepository = numberSeriesRepository;
        this.transactionService = transactionService;
    }

    /**
     * Serializes invoice-number generation until the surrounding transaction
     * commits or rolls back.
     */
    public String generateNextNumber(
            UUID organisationId,
            String financialYear,
            String seriesKey) {

        generationLock.lock();

        try {
            return transactionService.generate(organisationId, financialYear);
        } finally {
            if (TransactionSynchronizationManager.isActualTransactionActive()
                    && TransactionSynchronizationManager.isSynchronizationActive()) {

                TransactionSynchronizationManager.registerSynchronization(
                    new TransactionSynchronization() {
                        @Override
                        public void afterCompletion(int status) {
                            generationLock.unlock();
                        }
                    }
                );
            } else {
                generationLock.unlock();
            }
        }
    }

    public String generateNextNumber(UUID organisationId, String financialYear) {
        return generateNextNumber(organisationId, financialYear, DEFAULT_SERIES_KEY);
    }

    /**
     * Initializes or configures a series with custom prefix and padding.
     */
    public synchronized NumberSeries ensureSeriesInitialized(
            UUID organisationId,
            String financialYear,
            String seriesKey,
            String prefix,
            int padding) {

        return numberSeriesRepository
            .findByOrganisationIdAndFinancialYearAndSeriesKey(
                organisationId, financialYear, seriesKey
            )
            .orElseGet(() -> {
                NumberSeries newSeries = new NumberSeries(
                    organisationId,
                    financialYear,
                    seriesKey,
                    (prefix != null && !prefix.isBlank()) ? prefix : DEFAULT_PREFIX,
                    0L,
                    padding > 0 ? padding : DEFAULT_PADDING
                );

                return numberSeriesRepository.saveAndFlush(newSeries);
            });
    }
}
