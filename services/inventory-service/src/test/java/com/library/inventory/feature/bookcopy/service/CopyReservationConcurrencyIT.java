package com.library.inventory.feature.bookcopy.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.inventory.common.security.Role;
import com.library.inventory.support.ApiClient;
import com.library.inventory.support.EventContract;
import com.library.inventory.support.IntegrationTest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;

@IntegrationTest
class CopyReservationConcurrencyIT {

  private static final String RESERVATIONS = "/api/v1/copy-reservations";
  private static final String TOPIC = "circulation.loan.returned.v1";

  private final ApiClient api;
  private final KafkaTemplate<Object, Object> kafka;
  private final UUID bookId = UUID.randomUUID();

  CopyReservationConcurrencyIT(
      @Autowired ApiClient api, @Autowired KafkaTemplate<Object, Object> kafka) {
    this.api = api;
    this.kafka = kafka;
  }

  @ParameterizedTest
  @CsvSource({"1, 12", "3, 12", "8, 8"})
  void reserve_manyBorrowersAtOnce_neverLendsMoreThanTheCopies(int copies, int borrowers)
      throws Exception {
    addCopies(copies);
    List<Callable<String>> requests = Collections.nCopies(borrowers, this::reserveForNewLoan);

    var barcodes = new ArrayList<String>();
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      for (var result : executor.invokeAll(requests)) {
        if (!result.get().isEmpty()) {
          barcodes.add(result.get());
        }
      }
    }

    assertThat(barcodes).hasSize(Math.min(copies, borrowers)).doesNotHaveDuplicates();
    assertAvailable(copies - barcodes.size());
  }

  @Test
  void reserve_sameLoanTwice_returnsTheSameCopy() throws Exception {
    addCopies(2);
    Map<String, Object> body = Map.of("loanId", UUID.randomUUID(), "bookId", bookId);
    String first = api.read(api.post(Role.SERVICE, body, RESERVATIONS), "/data/barcode");

    api.post(Role.SERVICE, body, RESERVATIONS)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.barcode").value(first));
    assertAvailable(1);
  }

  @Test
  void returnedMessage_deliveredTwice_releasesCopyOnce() throws Exception {
    addCopies(1);
    UUID loanId = UUID.randomUUID();
    Map<String, Object> reservation = Map.of("loanId", loanId, "bookId", bookId);
    api.post(Role.SERVICE, reservation, RESERVATIONS).andExpect(status().isOk());
    String message =
        EventContract.message(TOPIC, Map.of("messageId", UUID.randomUUID(), "loanId", loanId));

    kafka.send(TOPIC, loanId.toString(), message);
    await().atMost(Duration.ofSeconds(20)).untilAsserted(() -> assertAvailable(1));
    assertThat(reserveForNewLoan()).isNotEmpty();
    kafka.send(TOPIC, loanId.toString(), message).get();

    // The repeated message must not free the copy that the second loan now holds.
    await()
        .during(Duration.ofSeconds(2))
        .atMost(Duration.ofSeconds(5))
        .untilAsserted(() -> assertAvailable(0));
    api.post(Role.SERVICE, reservation, RESERVATIONS)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("COPY_RESERVATION_RELEASED"));
  }

  /** Returns the barcode, or an empty text when no copy was left. */
  private String reserveForNewLoan() throws Exception {
    var result =
        api.post(Role.SERVICE, Map.of("loanId", UUID.randomUUID(), "bookId", bookId), RESERVATIONS);
    if (result.andReturn().getResponse().getStatus() == 200) {
      return api.read(result, "/data/barcode");
    }
    result.andExpect(jsonPath("$.errorCode").value("NO_COPY_AVAILABLE"));
    return "";
  }

  private void addCopies(int count) throws Exception {
    for (int i = 0; i < count; i++) {
      api.post(
              Role.LIBRARIAN,
              Map.of("bookId", bookId, "barcode", "BC-" + UUID.randomUUID()),
              "/api/v1/book-copies")
          .andExpect(status().isCreated());
    }
  }

  private void assertAvailable(int expected) throws Exception {
    api.get(Role.MEMBER, "/api/v1/book-copies/availability?bookId={id}", bookId)
        .andExpect(jsonPath("$.data.availableCopies").value(expected));
  }
}
