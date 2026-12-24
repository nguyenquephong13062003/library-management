package com.library.circulation.feature.loan.scheduler;

import com.library.circulation.common.config.CorrelationIdFilter;
import com.library.circulation.feature.loan.service.LoanBorrowingService;
import com.library.circulation.feature.loan.service.LoanReminderService;
import java.util.UUID;
import java.util.function.IntSupplier;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class LoanScheduler {

  private final LoanReminderService loanReminderService;
  private final LoanBorrowingService loanBorrowingService;

  @Scheduled(cron = "${library.jobs.reminder-cron}", zone = "${library.time-zone}")
  void sendReminders() {
    withCorrelationId(() -> {
      int dueSoon = runAllBatches(loanReminderService::announceDueSoon);
      int overdue = runAllBatches(loanReminderService::announceOverdue);
      log.info("Reminder job finished: {} due soon, {} overdue", dueSoon, overdue);
    });
  }

  @Scheduled(fixedDelayString = "${library.jobs.reconcile-delay}")
  void reconcilePending() {
    withCorrelationId(() -> {
      int completed = loanBorrowingService.reconcilePending();
      if (completed > 0) {
        log.info("Reconcile job completed {} pending loans", completed);
      }
    });
  }

  private static int runAllBatches(IntSupplier batch) {
    int total = 0;
    int size;
    do {
      size = batch.getAsInt();
      total += size;
    } while (size > 0);
    return total;
  }

  private static void withCorrelationId(Runnable job) {
    try (var ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY, "job-" + UUID.randomUUID())) {
      job.run();
    }
  }
}
