package com.library.circulation.feature.outbox.scheduler;

import com.library.circulation.feature.outbox.service.OutboxService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxScheduler {

  private final OutboxService outboxService;

  @Scheduled(fixedDelayString = "${library.jobs.outbox-delay}")
  void publishWaiting() {
    outboxService.publishWaiting();
  }
}
