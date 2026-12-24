package com.library.circulation.feature.outbox.service;

import com.library.circulation.feature.outbox.entity.OutboxEvent;
import com.library.circulation.feature.outbox.messaging.OutboxSender;
import com.library.circulation.feature.outbox.repository.OutboxEventRepository;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.json.JsonMapper;

/**
 * Stores messages in the caller's transaction and sends them afterwards.
 *
 * <p>A message is sent at least once: a crash between sending and marking it repeats it, and the
 * consumers skip message IDs they already know. Running several instances is safe for that reason.
 */
@Slf4j
@Service
@Transactional(readOnly = true)
public class OutboxService {

  private final OutboxEventRepository outboxEventRepository;
  private final OutboxSender outboxSender;
  private final JsonMapper jsonMapper;
  private final Clock clock;

  public OutboxService(
      OutboxEventRepository outboxEventRepository,
      OutboxSender outboxSender,
      JsonMapper jsonMapper,
      Clock clock,
      MeterRegistry meterRegistry) {
    this.outboxEventRepository = outboxEventRepository;
    this.outboxSender = outboxSender;
    this.jsonMapper = jsonMapper;
    this.clock = clock;
    Gauge.builder(
            "library.outbox.waiting",
            outboxEventRepository,
            OutboxEventRepository::countByPublishedAtIsNull)
        .description("Messages stored but not yet accepted by Kafka")
        .register(meterRegistry);
  }

  @Transactional(propagation = Propagation.MANDATORY)
  public void append(String topic, String key, Object message) {
    outboxEventRepository.save(
        OutboxEvent.create(topic, key, jsonMapper.writeValueAsString(message)));
  }

  /** Runs without a transaction, so waiting for Kafka never holds a database connection. */
  @Transactional(propagation = Propagation.NOT_SUPPORTED)
  public int publishWaiting() {
    List<OutboxEvent> waiting = outboxEventRepository.findTop100ByPublishedAtIsNullOrderById();
    List<CompletableFuture<?>> results =
        waiting.stream()
            .<CompletableFuture<?>>map(event ->
                outboxSender.send(event.getTopic(), event.getMessageKey(), event.getPayload()))
            .toList();
    List<OutboxEvent> published = new ArrayList<>();
    for (int i = 0; i < waiting.size(); i++) {
      try {
        results.get(i).join();
        waiting.get(i).markPublished(clock.instant());
        published.add(waiting.get(i));
      } catch (CompletionException ex) {
        log.warn("Kafka did not accept message {}; it will be sent again", waiting.get(i).getId());
      }
    }
    outboxEventRepository.saveAll(published);
    return published.size();
  }
}
