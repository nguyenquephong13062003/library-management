package com.library.notification.feature.notification.messaging;

import com.library.notification.common.config.CorrelationIdFilter;
import com.library.notification.feature.notification.entity.Notification;
import com.library.notification.feature.notification.entity.NotificationType;
import com.library.notification.feature.notification.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class LoanDueConsumer {

  static final String DUE_SOON = "circulation.loan.due-soon.v1";
  static final String OVERDUE = "circulation.loan.overdue.v1";

  private final NotificationService notificationService;

  @KafkaListener(topics = DUE_SOON)
  void onDueSoon(LoanDueMessage message) {
    deliver(NotificationType.DUE_SOON, message);
  }

  @KafkaListener(topics = OVERDUE)
  void onOverdue(LoanDueMessage message) {
    deliver(NotificationType.OVERDUE, message);
  }

  private void deliver(NotificationType type, LoanDueMessage message) {
    try (var ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY, message.correlationId())) {
      notificationService.deliver(
          message.messageId(),
          Notification.create(
              type,
              message.memberId(),
              message.memberUserId(),
              message.loanId(),
              message.bookTitle(),
              message.dueOn()));
    }
  }
}
