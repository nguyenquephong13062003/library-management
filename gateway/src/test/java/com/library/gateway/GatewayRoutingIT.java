package com.library.gateway;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.ReactiveJwtDecoder;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.testcontainers.containers.GenericContainer;
import reactor.core.publisher.Mono;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {"RATE_LIMIT_PER_SECOND=1", "RATE_LIMIT_BURST=5", "GATEWAY_RESPONSE_TIMEOUT=1s"})
@AutoConfigureWebTestClient
@Import(GatewayRoutingIT.RedisConfig.class)
class GatewayRoutingIT {

  private static final HttpServer CATALOG = startCatalog();
  private static final AtomicReference<String> RECEIVED_CORRELATION_ID = new AtomicReference<>();

  @Autowired private WebTestClient client;
  @MockitoBean private ReactiveJwtDecoder jwtDecoder;

  @DynamicPropertySource
  static void serviceUrls(DynamicPropertyRegistry registry) {
    registry.add("CATALOG_SERVICE_URL", () -> "http://localhost:" + CATALOG.getAddress().getPort());
    registry.add("MEMBER_SERVICE_URL", () -> "http://localhost:1");
  }

  @BeforeEach
  void acceptAnyTokenExceptBad() {
    given(jwtDecoder.decode(any()))
        .willAnswer(call -> {
          String token = call.getArgument(0);
          return "bad".equals(token)
              ? Mono.error(new BadJwtException("bad"))
              : Mono.just(Jwt.withTokenValue(token).header("alg", "none").subject(token).build());
        });
  }

  @AfterAll
  static void stopCatalog() {
    CATALOG.stop(0);
  }

  @Test
  void request_toKnownRoute_isForwardedWithCorrelationId() {
    get("/api/v1/books", newUser(), "demo-7")
        .expectStatus()
        .isOk()
        .expectHeader()
        .valueEquals("X-Correlation-Id", "demo-7")
        .expectBody(String.class)
        .isEqualTo("catalog");

    assertThat(RECEIVED_CORRELATION_ID).hasValue("demo-7");
  }

  @Test
  void request_withBadToken_isRejectedByTheGateway() {
    get("/api/v1/books", "bad", "demo-8")
        .expectStatus()
        .isUnauthorized()
        .expectHeader()
        .contentType(MediaType.APPLICATION_PROBLEM_JSON)
        .expectBody()
        .jsonPath("$.errorCode")
        .isEqualTo("UNAUTHENTICATED");
  }

  @Test
  void request_withoutToken_isRejectedByTheGateway() {
    client.get().uri("/api/v1/books").exchange().expectStatus().isUnauthorized();
  }

  @Test
  void request_toInternalEndpoint_isNotRouted() {
    client
        .post()
        .uri("/api/v1/copy-reservations")
        .headers(headers -> headers.setBearerAuth(newUser()))
        .exchange()
        .expectStatus()
        .isNotFound()
        .expectBody()
        .jsonPath("$.errorCode")
        .isEqualTo("RESOURCE_NOT_FOUND");
  }

  @Test
  void request_toStoppedService_returnsServiceUnavailable() {
    get("/api/v1/members", newUser(), "demo-9")
        .expectStatus()
        .isEqualTo(503)
        .expectBody()
        .jsonPath("$.errorCode")
        .isEqualTo("DEPENDENCY_UNAVAILABLE");
  }

  @Test
  void request_toSlowService_returnsServiceUnavailable() {
    get("/api/v1/books/slow", newUser(), "demo-10")
        .expectStatus()
        .isEqualTo(503)
        .expectBody()
        .jsonPath("$.errorCode")
        .isEqualTo("DEPENDENCY_UNAVAILABLE");
  }

  @Test
  void request_aboveTheLimit_isRejectedForThatUserOnly() {
    String busyUser = newUser();
    int rejected = 0;
    for (int i = 0; i < 12; i++) {
      var result =
          get("/api/v1/books", busyUser, "demo-11").expectBody(String.class).returnResult();
      if (result.getStatus().value() == 429) {
        rejected++;
      }
    }

    assertThat(rejected).isPositive();
    get("/api/v1/books", newUser(), "demo-12").expectStatus().isOk();
  }

  @Test
  void preflight_fromUnknownOrigin_isForbidden() {
    preflight("https://evil.example").expectStatus().isForbidden();
    preflight("http://localhost:3000").expectStatus().isOk();
  }

  private WebTestClient.ResponseSpec preflight(String origin) {
    return client
        .options()
        .uri("/api/v1/books")
        .header("Origin", origin)
        .header("Access-Control-Request-Method", "GET")
        .exchange();
  }

  private WebTestClient.ResponseSpec get(String path, String token, String correlationId) {
    return client
        .mutate()
        .responseTimeout(Duration.ofSeconds(10))
        .build()
        .get()
        .uri(path)
        .headers(headers -> headers.setBearerAuth(token))
        .header("X-Correlation-Id", correlationId)
        .exchange();
  }

  private static String newUser() {
    return UUID.randomUUID().toString();
  }

  private static HttpServer startCatalog() {
    try {
      HttpServer server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
      server.createContext(
          "/api/v1/books",
          exchange -> {
            RECEIVED_CORRELATION_ID.set(exchange.getRequestHeaders().getFirst("X-Correlation-Id"));
            byte[] body = "catalog".getBytes();
            exchange.getResponseHeaders().set("X-Correlation-Id", "from-service");
            exchange.sendResponseHeaders(200, body.length);
            exchange.getResponseBody().write(body);
            exchange.close();
          });
      // Never answers, so the gateway has to give up by itself.
      server.createContext("/api/v1/books/slow", exchange -> {});
      server.start();
      return server;
    } catch (IOException ex) {
      throw new IllegalStateException(ex);
    }
  }

  @TestConfiguration(proxyBeanMethods = false)
  static class RedisConfig {

    @Bean
    @ServiceConnection(name = "redis")
    GenericContainer<?> redis() {
      return new GenericContainer<>("redis:8-alpine").withExposedPorts(6379);
    }
  }
}
