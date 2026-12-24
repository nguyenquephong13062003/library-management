package com.library.inventory.feature.bookcopy.messaging;

import com.library.inventory.common.config.CorrelationIdFilter;
import com.library.inventory.feature.bookcopy.service.CopyReservationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoanReturnedConsumer {

  static final String TOPIC = "circulation.loan.returned.v1";

  private final CopyReservationService copyReservationService;

  @KafkaListener(topics = TOPIC)
  void onLoanReturned(LoanReturnedMessage message) {
    try (var ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY, message.correlationId())) {
      copyReservationService.releaseReturnedCopy(message.messageId(), message.loanId());
    }
  }
}
