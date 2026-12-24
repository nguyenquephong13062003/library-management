package com.library.circulation.common.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.library.circulation.common.exception.BusinessException;
import com.library.circulation.common.exception.CommonErrorCode;
import com.library.circulation.support.IntegrationTest;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

@IntegrationTest
class RemoteCallerIT {

  private final RemoteCaller remoteCaller;
  private final AtomicInteger calls = new AtomicInteger();
  private final String service = "service-" + UUID.randomUUID();

  RemoteCallerIT(@Autowired RemoteCaller remoteCaller) {
    this.remoteCaller = remoteCaller;
  }

  @Test
  void call_oneNetworkError_isRetried() {
    String result =
        remoteCaller.call(
            service,
            () -> {
              if (calls.incrementAndGet() == 1) {
                throw new ResourceAccessException("connection reset");
              }
              return "ok";
            });

    assertThat(result).isEqualTo("ok");
    assertThat(calls).hasValue(2);
  }

  @Test
  void call_clientError_reachesCallerWithoutRetry() {
    assertThatThrownBy(() ->
            remoteCaller.call(
                service,
                () -> {
                  calls.incrementAndGet();
                  throw new HttpClientErrorException(HttpStatus.NOT_FOUND);
                }))
        .isInstanceOf(HttpClientErrorException.class);

    assertThat(calls).hasValue(1);
  }

  @Test
  void call_serviceStaysDown_opensCircuitAndStopsCalling() {
    for (int i = 0; i < 6; i++) {
      assertThatThrownBy(this::callBrokenService)
          .isInstanceOfSatisfying(
              BusinessException.class,
              ex ->
                  assertThat(ex.getErrorCode()).isEqualTo(CommonErrorCode.DEPENDENCY_UNAVAILABLE));
    }

    // Ten failures open the circuit, so the remaining attempts never leave this service.
    assertThat(calls).hasValue(10);
  }

  private void callBrokenService() {
    remoteCaller.call(
        service,
        () -> {
          calls.incrementAndGet();
          throw new ResourceAccessException("connection refused");
        });
  }
}
