package com.library.fine.feature.fine.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record FinePolicyResponse(
    UUID id, BigDecimal dailyRate, LocalDate validFrom, LocalDate validTo) {}
