package com.library.circulation.feature.loan.messaging;

import com.library.circulation.common.config.CorrelationIdFilter;
import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.event.LoanEvent;
import com.library.circulation.feature.outbox.service.OutboxService;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

/** Writes loan events to the outbox, in the transaction that changes the loan. */
@Component
@RequiredArgsConstructor
public class LoanEventPublisher {

  static final String RETURNED = "circulation.loan.returned.v1";
  static final String DUE_SOON = "circulation.loan.due-soon.v1";
  static final String OVERDUE = "circulation.loan.overdue.v1";

  private final OutboxService outboxService;
  private final LibraryCalendar calendar;

  public void returned(Loan loan) {
    publish(RETURNED, loan);
  }

  public void dueSoon(Loan loan) {
    publish(DUE_SOON, loan);
  }

  public void overdue(Loan loan) {
    publish(OVERDUE, loan);
  }

  private void publish(String topic, Loan loan) {
    String correlationId =
        Optional.ofNullable(MDC.get(CorrelationIdFilter.MDC_KEY))
            .orElseGet(() -> UUID.randomUUID().toString());
    outboxService.append(
        topic,
        loan.getId().toString(),
        LoanEvent.of(loan, calendar.now(), MDC.get("traceId"), correlationId));
  }
}
