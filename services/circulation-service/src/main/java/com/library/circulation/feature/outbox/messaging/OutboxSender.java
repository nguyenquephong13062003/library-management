package com.library.circulation.feature.outbox.messaging;

import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OutboxSender {

  private final KafkaTemplate<Object, Object> kafkaTemplate;

  /** Completes when every in-sync replica has the message. */
  public CompletableFuture<?> send(String topic, String key, String payload) {
    return kafkaTemplate.send(topic, key, payload);
  }
}
