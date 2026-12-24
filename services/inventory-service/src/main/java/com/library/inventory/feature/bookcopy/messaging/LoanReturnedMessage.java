package com.library.inventory.feature.bookcopy.messaging;

import java.util.UUID;

/** The fields of circulation.loan.returned.v1 used here; see contracts/events. */
public record LoanReturnedMessage(UUID messageId, String correlationId, UUID loanId) {}
