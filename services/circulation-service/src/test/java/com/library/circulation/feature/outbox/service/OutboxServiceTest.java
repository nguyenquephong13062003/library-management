package com.library.circulation.feature.outbox.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

import com.library.circulation.feature.outbox.entity.OutboxEvent;
import com.library.circulation.feature.outbox.messaging.OutboxSender;
import com.library.circulation.feature.outbox.repository.OutboxEventRepository;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import java.time.Clock;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class OutboxServiceTest {

  @Mock private OutboxEventRepository repository;
  @Mock private OutboxSender sender;

  @Test
  void publishWaiting_oneMessageRefused_keepsItForTheNextRun() {
    OutboxEvent accepted = OutboxEvent.create("topic", "accepted", "{}");
    OutboxEvent refused = OutboxEvent.create("topic", "refused", "{}");
    given(repository.findTop100ByPublishedAtIsNullOrderById())
        .willReturn(List.of(refused, accepted));
    given(sender.send(any(), eq("accepted"), any()))
        .willAnswer(call -> CompletableFuture.completedFuture(null));
    given(sender.send(any(), eq("refused"), any()))
        .willAnswer(call -> CompletableFuture.failedFuture(new IllegalStateException("down")));
    var service =
        new OutboxService(
            repository,
            sender,
            JsonMapper.builder().build(),
            Clock.systemUTC(),
            new SimpleMeterRegistry());

    int published = service.publishWaiting();

    assertThat(published).isEqualTo(1);
    assertThat(refused.getPublishedAt()).isNull();
    verify(repository).saveAll(List.of(accepted));
  }
}
