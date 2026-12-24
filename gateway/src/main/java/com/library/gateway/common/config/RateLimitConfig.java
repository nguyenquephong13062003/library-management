package com.library.gateway.common.config;

import java.net.InetSocketAddress;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ServerWebExchange;

@Configuration(proxyBeanMethods = false)
public class RateLimitConfig {

  /** One budget per signed-in user. The address is a fallback; routes require a token anyway. */
  @Bean
  KeyResolver userKeyResolver() {
    return exchange ->
        exchange
            .getPrincipal()
            .map(principal -> "user:" + principal.getName())
            .defaultIfEmpty("address:" + address(exchange));
  }

  private static String address(ServerWebExchange exchange) {
    InetSocketAddress remote = exchange.getRequest().getRemoteAddress();
    return remote == null ? "unknown" : remote.getAddress().getHostAddress();
  }
}
