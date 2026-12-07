package org.paytrack.com.invoicing.service;

import org.paytrack.com.invoicing.domain.NumberSeries;
import org.paytrack.com.invoicing.repository.NumberSeriesRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class InvoiceNumberTransactionService {

    private final NumberSeriesRepository repository;

    public InvoiceNumberTransactionService(NumberSeriesRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public String generate(UUID organisationId, String financialYear) {

        NumberSeries series = repository
            .findForUpdate(organisationId, financialYear, InvoiceNumberService.DEFAULT_SERIES_KEY)
            .orElseGet(() -> {
                long maximum = repository.findMaximumCurrentValue(
                    organisationId, financialYear
                );

                NumberSeries created = new NumberSeries(
                    organisationId,
                    financialYear,
                    InvoiceNumberService.DEFAULT_SERIES_KEY,
                    InvoiceNumberService.DEFAULT_PREFIX,
                    maximum,
                    InvoiceNumberService.DEFAULT_PADDING
                );

                return repository.saveAndFlush(created);
            });

        long maximum = repository.findMaximumCurrentValue(
            organisationId, financialYear
        );

        if (series.getCurrentValue() < maximum) {
            series.setCurrentValue(maximum);
        }

        long next = series.getCurrentValue() + 1;
        series.setCurrentValue(next);
        repository.saveAndFlush(series);

        String prefix = series.getPrefix().endsWith("/")
            ? series.getPrefix()
            : series.getPrefix() + "/";

        return String.format(
            "%s%s/%0" + series.getPadding() + "d",
            prefix, financialYear, next
        );
    }
}
