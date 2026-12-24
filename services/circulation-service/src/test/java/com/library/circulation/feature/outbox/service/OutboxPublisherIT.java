package com.library.circulation.feature.outbox.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

import com.library.circulation.common.security.Role;
import com.library.circulation.support.ApiClient;
import com.library.circulation.support.IntegrationTest;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.listener.MessageListener;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class OutboxPublisherIT {

  private static final String TOPIC = "circulation.loan.returned.v1";

  @Autowired private ApiClient api;
  @Autowired private OutboxService outboxService;
  @Autowired private JsonMapper jsonMapper;
  @Autowired private ConcurrentKafkaListenerContainerFactory<Object, Object> listenerFactory;

  @Test
  void publishWaiting_returnedLoan_sendsMessageThatMatchesTheContract() throws Exception {
    UUID bookId = UUID.randomUUID();
    String loanId =
        api.read(api.borrow(UUID.randomUUID(), bookId, UUID.randomUUID().toString()), "/data/id");
    api.post(Role.LIBRARIAN, null, "/api/v1/loans/{id}/return", loanId);

    outboxService.publishWaiting();

    List<ConsumerRecord<Object, Object>> received = new CopyOnWriteArrayList<>();
    var container = listenerFactory.createContainer(TOPIC);
    container.getContainerProperties().setGroupId("test-" + UUID.randomUUID());
    container
        .getContainerProperties()
        .setMessageListener((MessageListener<Object, Object>) received::add);
    var consumerProperties = new Properties();
    consumerProperties.setProperty("auto.offset.reset", "earliest");
    container.getContainerProperties().setKafkaConsumerProperties(consumerProperties);
    container.start();
    try {
      await()
          .atMost(Duration.ofSeconds(20))
          .until(() -> received.stream().anyMatch(record -> loanId.equals(record.key())));
    } finally {
      container.stop();
    }
    JsonNode message =
        jsonMapper.readTree(
            received.stream()
                .filter(record -> loanId.equals(record.key()))
                .findFirst()
                .orElseThrow()
                .value()
                .toString());
    JsonNode contract =
        jsonMapper.readTree(
            Files.readString(Path.of("../../contracts/events/" + TOPIC + ".schema.json")));
    assertThat(fields(message))
        .containsExactlyInAnyOrderElementsOf(fields(contract.get("properties")));
    assertThat(message.get("schemaVersion").asInt()).isEqualTo(1);
    assertThat(message.get("dueOn").asString()).matches("\\d{4}-\\d{2}-\\d{2}");
    assertThat(message.get("returnedAt").asString()).endsWith("Z");
    assertThat(message.get("correlationId").asString()).isNotBlank();
  }

  private List<String> fields(JsonNode node) {
    return List.copyOf(jsonMapper.convertValue(node, Map.class).keySet());
  }
}
