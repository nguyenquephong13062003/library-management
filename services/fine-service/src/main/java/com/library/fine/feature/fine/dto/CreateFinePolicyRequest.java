package com.library.fine.feature.fine.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateFinePolicyRequest(
    @NotNull @Positive @DecimalMax("10000000") @Digits(integer = 8, fraction = 2)
        BigDecimal dailyRate,
    @NotNull LocalDate validFrom) {}
