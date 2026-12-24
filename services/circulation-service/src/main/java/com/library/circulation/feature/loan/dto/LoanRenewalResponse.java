package com.library.circulation.feature.loan.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record LoanRenewalResponse(
    UUID id, int renewalNumber, LocalDate previousDueOn, LocalDate newDueOn, Instant renewedAt) {}
