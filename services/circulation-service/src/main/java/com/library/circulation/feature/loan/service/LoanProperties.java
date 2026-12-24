package com.library.circulation.feature.loan.service;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/** Lending rules. A change affects new loans and renewals only; stored due dates stay. */
@Validated
@ConfigurationProperties("library.loans")
public record LoanProperties(
    @Positive int loanDays,
    @Positive int maxActiveLoans,
    @Positive int renewalDays,
    @PositiveOrZero int maxRenewals,
    @PositiveOrZero int dueSoonDays,
    @NotNull Duration pendingTimeout) {}
