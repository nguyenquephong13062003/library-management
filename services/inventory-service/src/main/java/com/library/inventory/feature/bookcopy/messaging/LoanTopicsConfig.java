package com.library.inventory.feature.bookcopy.messaging;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;
import org.springframework.kafka.core.KafkaAdmin.NewTopics;

@Configuration(proxyBeanMethods = false)
public class LoanTopicsConfig {

  private static final int PARTITIONS = 3;

  /** Declared here too, so that this service can start before circulation-service. */
  @Bean
  NewTopics loanTopics() {
    return new NewTopics(
        TopicBuilder.name(LoanReturnedConsumer.TOPIC).partitions(PARTITIONS).build(),
        TopicBuilder.name(LoanReturnedConsumer.TOPIC + ".inventory-service.dlt")
            .partitions(1)
            .build());
  }
}
