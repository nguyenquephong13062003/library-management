package com.library.gateway.common.config;

import java.time.Duration;
import org.springframework.cloud.gateway.config.HttpClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class HttpClientConfig {

  private static final Duration DNS_CACHE = Duration.ofSeconds(5);

  /**
   * Docker answers DNS queries with a lifetime of 10 minutes. A service gets a new address when it
   * is redeployed, so without this limit the gateway would keep calling the old one.
   */
  @Bean
  HttpClientCustomizer shortDnsCache() {
    return client -> client.resolver(resolver -> resolver.cacheMaxTimeToLive(DNS_CACHE));
  }
}
