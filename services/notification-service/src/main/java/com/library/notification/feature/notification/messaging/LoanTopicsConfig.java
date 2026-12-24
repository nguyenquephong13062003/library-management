package com.library.notification.feature.notification.messaging;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin.NewTopics;

@Configuration(proxyBeanMethods = false)
public class LoanTopicsConfig {

  private static final int PARTITIONS = 3;
  private static final String DEAD_LETTERS = ".notification-service.dlt";

  /** Declared here too, so that this service can start before circulation-service. */
  @Bean
  NewTopics loanTopics() {
    return new NewTopics(
        TopicBuilder.name(LoanDueConsumer.DUE_SOON).partitions(PARTITIONS).build(),
        TopicBuilder.name(LoanDueConsumer.OVERDUE).partitions(PARTITIONS).build(),
        TopicBuilder.name(LoanDueConsumer.DUE_SOON + DEAD_LETTERS).partitions(1).build(),
        TopicBuilder.name(LoanDueConsumer.OVERDUE + DEAD_LETTERS).partitions(1).build());
  }
}
