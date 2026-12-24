package com.library.circulation.feature.loan.dto;

import com.library.circulation.feature.loan.entity.LoanStatus;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/** Query parameters of the loan list. The due date range is [dueFrom, dueTo). */
public record LoanSearchRequest(
    UUID memberId, Set<LoanStatus> status, Boolean overdue, LocalDate dueFrom, LocalDate dueTo) {}
