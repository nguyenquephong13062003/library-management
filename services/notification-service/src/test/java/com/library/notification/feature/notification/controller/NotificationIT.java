package com.library.notification.feature.notification.controller;

import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.notification.common.security.Role;
import com.library.notification.support.ApiClient;
import com.library.notification.support.EventContract;
import com.library.notification.support.IntegrationTest;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class NotificationIT {

  private static final String DUE_SOON = "circulation.loan.due-soon.v1";
  private static final String OVERDUE = "circulation.loan.overdue.v1";
  private static final String NOTIFICATIONS = "/api/v1/notifications";

  @Autowired private ApiClient api;
  @Autowired private KafkaTemplate<Object, Object> kafka;

  private final UUID reader = UUID.randomUUID();

  @Test
  void dueSoonMessage_deliveredTwice_createsOneReadableNotice() throws Exception {
    UUID messageId = UUID.randomUUID();
    UUID loanId = UUID.randomUUID();
    send(DUE_SOON, messageId, loanId);
    send(DUE_SOON, messageId, loanId);
    // Same partition key, so this one is handled only after both copies above.
    send(DUE_SOON, UUID.randomUUID(), loanId, "2027-01-08");

    awaitNotices(2);
    list("?sort=dueOn,asc")
        .andExpect(jsonPath("$.data[0].type").value("DUE_SOON"))
        .andExpect(
            jsonPath("$.data[0].message")
                .value("Sách \"Dế Mèn phiêu lưu ký\" cần được trả chậm nhất ngày 01/01/2027"));
  }

  @Test
  void markRead_ownNotice_removesItFromUnreadList() throws Exception {
    send(OVERDUE, UUID.randomUUID(), UUID.randomUUID());
    awaitNotices(1);
    String id = api.read(list("?unread=true"), "/data/0/id");

    ResultActions first = read(reader, id);
    first.andExpect(status().isOk()).andExpect(jsonPath("$.data.readAt").isNotEmpty());
    list("?unread=true").andExpect(jsonPath("$.data", hasSize(0)));
    list("?unread=false").andExpect(jsonPath("$.data", hasSize(1)));
    read(reader, id).andExpect(status().isOk()).andExpect(jsonPath("$.data.id").value(id));
  }

  @Test
  void markRead_noticeOfAnotherReader_returnsNotFound() throws Exception {
    send(OVERDUE, UUID.randomUUID(), UUID.randomUUID());
    awaitNotices(1);
    String id = api.read(list(""), "/data/0/id");

    read(UUID.randomUUID(), id)
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("NOTIFICATION_NOT_FOUND"));
  }

  @Test
  void listMine_malformedFilter_returnsBadRequest() throws Exception {
    list("?unread=maybe").andExpect(status().isBadRequest());
  }

  private void awaitNotices(int count) {
    await()
        .atMost(Duration.ofSeconds(20))
        .untilAsserted(() -> list("").andExpect(jsonPath("$.data", hasSize(count))));
  }

  private ResultActions list(String query) throws Exception {
    return api.send(Role.MEMBER, reader, HttpMethod.GET, null, NOTIFICATIONS + query);
  }

  private ResultActions read(UUID userId, String id) throws Exception {
    return api.send(Role.MEMBER, userId, HttpMethod.POST, null, NOTIFICATIONS + "/{id}/read", id);
  }

  private void send(String topic, UUID messageId, UUID loanId) throws Exception {
    send(topic, messageId, loanId, "2027-01-01");
  }

  private void send(String topic, UUID messageId, UUID loanId, String dueOn) throws Exception {
    String message =
        EventContract.message(
            topic,
            Map.of(
                "messageId", messageId, "loanId", loanId, "memberUserId", reader, "dueOn", dueOn));
    kafka.send(topic, loanId.toString(), message).get();
  }
}
