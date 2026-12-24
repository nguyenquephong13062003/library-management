package com.library.circulation.support;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

import com.library.circulation.common.security.Role;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import tools.jackson.databind.json.JsonMapper;

/** Sends requests as a given role and user. */
public class ApiClient {

  public static final UUID DEFAULT_USER = UUID.fromString("00000000-0000-0000-0000-000000000001");

  private final MockMvc mockMvc;
  private final JsonMapper jsonMapper;

  public ApiClient(MockMvc mockMvc, JsonMapper jsonMapper) {
    this.mockMvc = mockMvc;
    this.jsonMapper = jsonMapper;
  }

  public ResultActions get(Role role, String uri, Object... variables) throws Exception {
    return send(role, DEFAULT_USER, HttpMethod.GET, null, uri, variables);
  }

  public ResultActions post(Role role, Object body, String uri, Object... variables)
      throws Exception {
    return send(role, DEFAULT_USER, HttpMethod.POST, body, uri, variables);
  }

  public ResultActions put(Role role, Object body, String uri, Object... variables)
      throws Exception {
    return send(role, DEFAULT_USER, HttpMethod.PUT, body, uri, variables);
  }

  public ResultActions delete(Role role, String uri, Object... variables) throws Exception {
    return send(role, DEFAULT_USER, HttpMethod.DELETE, null, uri, variables);
  }

  public ResultActions send(
      Role role, UUID userId, HttpMethod method, Object body, String uri, Object... variables)
      throws Exception {
    var request =
        MockMvcRequestBuilders.request(method, uri, variables)
            .with(
                jwt()
                    .jwt(token -> token.subject(userId.toString()))
                    .authorities(new SimpleGrantedAuthority("ROLE_" + role)));
    if (body != null) {
      request
          .contentType(MediaType.APPLICATION_JSON)
          .content(body instanceof String json ? json : jsonMapper.writeValueAsString(body));
    }
    return mockMvc.perform(request);
  }

  /** Borrows a book as a librarian with the given Idempotency-Key. */
  public ResultActions borrow(UUID memberId, UUID bookId, String idempotencyKey) throws Exception {
    return mockMvc.perform(
        MockMvcRequestBuilders.post("/api/v1/loans")
            .header("Idempotency-Key", idempotencyKey)
            .contentType(MediaType.APPLICATION_JSON)
            .content(jsonMapper.writeValueAsString(Map.of("memberId", memberId, "bookId", bookId)))
            .with(
                jwt()
                    .jwt(token -> token.subject(DEFAULT_USER.toString()))
                    .authorities(new SimpleGrantedAuthority("ROLE_LIBRARIAN"))));
  }

  /** Reads one value, for example the ID of a record that was just created. */
  public String read(ResultActions result, String pointer) throws Exception {
    return jsonMapper
        .readTree(result.andReturn().getResponse().getContentAsByteArray())
        .at(pointer)
        .asString();
  }
}
