package com.library.notification.common.config;

import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.TopicPartition;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.KafkaOperations;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.kafka.support.ExponentialBackOffWithMaxRetries;
import org.springframework.kafka.support.converter.RecordMessageConverter;
import org.springframework.kafka.support.converter.StringJacksonJsonMessageConverter;
import tools.jackson.databind.json.JsonMapper;

@Slf4j
@Configuration(proxyBeanMethods = false)
public class KafkaConsumerConfig {

  private static final int MAX_RETRIES = 4;
  private static final long FIRST_WAIT_MILLIS = 500;
  private static final double BACKOFF_MULTIPLIER = 2.0;

  @Bean
  RecordMessageConverter recordMessageConverter(JsonMapper jsonMapper) {
    return new StringJacksonJsonMessageConverter(jsonMapper);
  }

  /** Retries a few times, then parks the message in this service's own dead-letter topic. */
  @Bean
  DefaultErrorHandler kafkaErrorHandler(
      KafkaOperations<?, ?> kafkaOperations,
      MeterRegistry meterRegistry,
      @Value("${spring.application.name}") String applicationName) {
    var recoverer =
        new DeadLetterPublishingRecoverer(
            kafkaOperations,
            (consumed, ex) -> {
              log.error("Message moved to dead letters, topic {}", consumed.topic(), ex);
              // Prometheus alerts on this counter.
              meterRegistry.counter("library.dead.letters", "topic", consumed.topic()).increment();
              return new TopicPartition(consumed.topic() + "." + applicationName + ".dlt", -1);
            });
    var backOff = new ExponentialBackOffWithMaxRetries(MAX_RETRIES);
    backOff.setInitialInterval(FIRST_WAIT_MILLIS);
    backOff.setMultiplier(BACKOFF_MULTIPLIER);
    return new DefaultErrorHandler(recoverer, backOff);
  }
}
