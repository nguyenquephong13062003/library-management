package com.library.fine.feature.fine.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.fine.common.security.Role;
import com.library.fine.support.ApiClient;
import com.library.fine.support.EventContract;
import com.library.fine.support.IntegrationTest;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.kafka.core.KafkaTemplate;

@IntegrationTest
class FineCalculationIT {

  private static final String TOPIC = "circulation.loan.returned.v1";
  private static final String FINES = "/api/v1/fines";

  @Autowired private ApiClient api;
  @Autowired private KafkaTemplate<Object, Object> kafka;
  @Autowired private JdbcClient jdbcClient;

  private final UUID loanId = UUID.randomUUID();
  private final UUID owner = UUID.randomUUID();

  /** 17:00 UTC is midnight in Vietnam, so the last two rows are different days there. */
  @ParameterizedTest
  @CsvSource({
    "2026-12-23T03:00:00Z, 3, 15000",
    "2026-12-20T17:00:00Z, 1, 5000",
    "2026-12-20T16:59:59Z, 0, 0"
  })
  void returnedMessage_dueOnTwentieth_chargesPerVietnameseDay(
      String returnedAt, int daysLate, int amount) throws Exception {
    send(UUID.randomUUID(), returnedAt);

    if (daysLate == 0) {
      api.get(Role.LIBRARIAN, FINES + "?loanId={id}", loanId)
          .andExpect(status().isOk())
          .andExpect(jsonPath("$.data", hasSize(0)));
    } else {
      api.get(Role.LIBRARIAN, FINES + "?loanId={id}", loanId)
          .andExpect(jsonPath("$.data", hasSize(1)))
          .andExpect(jsonPath("$.data[0].daysLate").value(daysLate))
          .andExpect(jsonPath("$.data[0].dailyRate").value(5000))
          .andExpect(jsonPath("$.data[0].amount").value(amount));
    }
  }

  @Test
  void returnedMessage_deliveredTwice_chargesOnce() throws Exception {
    UUID messageId = UUID.randomUUID();
    send(messageId, "2026-12-23T03:00:00Z");
    send(messageId, "2026-12-23T03:00:00Z");

    api.get(Role.LIBRARIAN, FINES + "?loanId={id}", loanId)
        .andExpect(jsonPath("$.data", hasSize(1)));
  }

  @Test
  void anyRead_byReader_showsOwnFinesOnly() throws Exception {
    send(UUID.randomUUID(), "2026-12-23T03:00:00Z");
    var own = api.send(Role.MEMBER, owner, HttpMethod.GET, null, FINES);
    own.andExpect(status().isOk()).andExpect(jsonPath("$.data", hasSize(1)));
    String id = api.read(own, "/data/0/id");

    api.send(Role.MEMBER, owner, HttpMethod.GET, null, FINES + "/{id}", id)
        .andExpect(status().isOk());
    api.send(Role.MEMBER, UUID.randomUUID(), HttpMethod.GET, null, FINES + "/{id}", id)
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("FINE_NOT_FOUND"));
    api.send(Role.MEMBER, UUID.randomUUID(), HttpMethod.GET, null, FINES + "?loanId={id}", loanId)
        .andExpect(jsonPath("$.data", hasSize(0)));
  }

  @Test
  void brokenMessage_isParkedAndDoesNotBlockTheNextOne() throws Exception {
    kafka.send(TOPIC, loanId.toString(), "not json").get();

    send(UUID.randomUUID(), "2026-12-23T03:00:00Z");

    api.get(Role.LIBRARIAN, FINES + "?loanId={id}", loanId)
        .andExpect(jsonPath("$.data", hasSize(1)));
  }

  /** Sends the message and waits until it has been handled. */
  private void send(UUID messageId, String returnedAt) throws Exception {
    Map<String, Object> fields = new HashMap<>();
    fields.put("messageId", messageId);
    fields.put("loanId", loanId);
    fields.put("memberUserId", owner);
    fields.put("dueOn", "2026-12-20");
    fields.put("returnedAt", returnedAt);
    kafka.send(TOPIC, loanId.toString(), EventContract.message(TOPIC, fields)).get();
    await()
        .atMost(Duration.ofSeconds(20))
        .untilAsserted(() ->
            assertThat(
                    jdbcClient
                        .sql("select count(*) from processed_messages where message_id = ?")
                        .param(messageId)
                        .query(Long.class)
                        .single())
                .isEqualTo(1));
  }
}
