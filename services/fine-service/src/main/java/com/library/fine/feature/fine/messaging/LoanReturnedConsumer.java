package com.library.fine.feature.fine.messaging;

import com.library.fine.common.config.CorrelationIdFilter;
import com.library.fine.common.config.LibraryCalendar;
import com.library.fine.feature.fine.entity.ReturnedLoan;
import com.library.fine.feature.fine.service.FineService;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoanReturnedConsumer {

  static final String TOPIC = "circulation.loan.returned.v1";

  private final FineService fineService;
  private final LibraryCalendar calendar;

  @KafkaListener(topics = TOPIC)
  void onLoanReturned(LoanReturnedMessage message) {
    try (var ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY, message.correlationId())) {
      fineService.chargeIfLate(
          message.messageId(),
          new ReturnedLoan(
              message.loanId(),
              message.memberId(),
              message.memberUserId(),
              message.bookTitle(),
              message.dueOn(),
              calendar.toDate(message.returnedAt())));
    }
  }
}
