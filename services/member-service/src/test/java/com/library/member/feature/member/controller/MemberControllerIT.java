package com.library.member.feature.member.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.member.common.security.Role;
import com.library.member.support.ApiClient;
import com.library.member.support.IntegrationTest;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;

@IntegrationTest
class MemberControllerIT {

  private static final String MEMBERS = "/api/v1/members";

  private final ApiClient api;

  MemberControllerIT(@Autowired ApiClient api) {
    this.api = api;
  }

  @Test
  void create_validMember_getsActiveCardAndLowercaseEmail() throws Exception {
    Map<String, Object> body = member("Trần Thị Bưởi");
    body.put("email", body.get("email").toString().toUpperCase());

    api.post(Role.LIBRARIAN, body, MEMBERS)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.cardStatus").value("ACTIVE"))
        .andExpect(jsonPath("$.data.email").value(body.get("email").toString().toLowerCase()));
  }

  @ParameterizedTest
  @CsvSource({
    "cardNumber, MEMBER_CARD_NUMBER_EXISTS",
    "email, MEMBER_EMAIL_EXISTS",
    "userId, MEMBER_USER_EXISTS"
  })
  void create_duplicateField_returnsItsOwnError(String field, String errorCode) throws Exception {
    Map<String, Object> first = member("Một");
    create(first);
    Map<String, Object> second = member("Hai");
    second.put(field, first.get(field));

    api.post(Role.LIBRARIAN, second, MEMBERS)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value(errorCode));
  }

  @Test
  void create_invalidEmail_returnsBadRequest() throws Exception {
    Map<String, Object> body = member("Sai email");
    body.put("email", "khong-phai-email");

    api.post(Role.LIBRARIAN, body, MEMBERS)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("email"));
  }

  @Test
  void getById_byReader_showsOwnRecordOnly() throws Exception {
    Map<String, Object> body = member("Chủ thẻ");
    String id = create(body);
    UUID owner = (UUID) body.get("userId");

    api.send(Role.MEMBER, owner, HttpMethod.GET, null, MEMBERS + "/{id}", id)
        .andExpect(status().isOk());
    api.send(Role.MEMBER, owner, HttpMethod.GET, null, MEMBERS + "/me")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.id").value(id));
    api.send(Role.MEMBER, UUID.randomUUID(), HttpMethod.GET, null, MEMBERS + "/{id}", id)
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("MEMBER_NOT_FOUND"));
  }

  @Test
  void update_extendCard_changesExpiryAndRejectsStaleVersion() throws Exception {
    Map<String, Object> body = member("Gia hạn thẻ");
    String id = create(body);
    Map<String, Object> change = new HashMap<>();
    change.put("fullName", "Gia hạn thẻ");
    change.put("email", body.get("email"));
    change.put("cardExpiresOn", "2031-12-31");
    change.put("version", 0);

    api.put(Role.LIBRARIAN, change, MEMBERS + "/{id}", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.cardExpiresOn").value("2031-12-31"));
    api.put(Role.LIBRARIAN, change, MEMBERS + "/{id}", id)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("VERSION_CONFLICT"));
  }

  @Test
  void cardStatus_throughWholeLife_followsAllowedOrder() throws Exception {
    String id = create(member("Vòng đời thẻ"));

    action(id, "reactivate", 409, null);
    action(id, "suspend", 200, "SUSPENDED");
    action(id, "suspend", 409, null);
    action(id, "reactivate", 200, "ACTIVE");
    action(id, "close", 200, "CLOSED");
    action(id, "reactivate", 409, null);
  }

  @Test
  void search_byNameAndStatus_ignoresAccents() throws Exception {
    String id = create(member("Đặng Thùy Trâm"));
    action(id, "suspend", 200, "SUSPENDED");

    api.get(Role.LIBRARIAN, MEMBERS + "?q=dang thuy&cardStatus=SUSPENDED")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(1)))
        .andExpect(jsonPath("$.data[0].id").value(id));
    api.get(Role.LIBRARIAN, MEMBERS + "?q=dang thuy&cardStatus=ACTIVE")
        .andExpect(jsonPath("$.data", hasSize(0)));
  }

  private void action(String id, String action, int expectedStatus, String expectedCard)
      throws Exception {
    var result = api.post(Role.LIBRARIAN, null, MEMBERS + "/{id}/" + action, id);
    result.andExpect(status().is(expectedStatus));
    if (expectedCard == null) {
      result.andExpect(jsonPath("$.errorCode").value("MEMBER_CARD_STATUS_CONFLICT"));
    } else {
      result.andExpect(jsonPath("$.data.cardStatus").value(expectedCard));
    }
  }

  private String create(Map<String, Object> body) throws Exception {
    return api.read(
        api.post(Role.LIBRARIAN, body, MEMBERS).andExpect(status().isCreated()), "/data/id");
  }

  private static Map<String, Object> member(String name) {
    String unique = UUID.randomUUID().toString().substring(0, 8);
    return new HashMap<>(
        Map.of(
            "userId",
            UUID.randomUUID(),
            "cardNumber",
            "TV-" + unique,
            "fullName",
            name,
            "email",
            unique + "@example.com",
            "cardExpiresOn",
            "2030-12-31"));
  }
}
