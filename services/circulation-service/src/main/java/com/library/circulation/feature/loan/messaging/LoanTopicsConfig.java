package com.library.circulation.feature.loan.messaging;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin.NewTopics;

@Configuration(proxyBeanMethods = false)
public class LoanTopicsConfig {

  private static final int PARTITIONS = 3;

  @Bean
  NewTopics loanTopics() {
    return new NewTopics(
        TopicBuilder.name(LoanEventPublisher.RETURNED).partitions(PARTITIONS).build(),
        TopicBuilder.name(LoanEventPublisher.DUE_SOON).partitions(PARTITIONS).build(),
        TopicBuilder.name(LoanEventPublisher.OVERDUE).partitions(PARTITIONS).build());
  }
}
