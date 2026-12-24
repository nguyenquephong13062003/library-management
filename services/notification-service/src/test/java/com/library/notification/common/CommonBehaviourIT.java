package com.library.notification.common;

import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.notification.support.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class CommonBehaviourIT {

  private final MockMvc mockMvc;

  CommonBehaviourIT(@Autowired MockMvc mockMvc) {
    this.mockMvc = mockMvc;
  }

  @Test
  void request_withCorrelationId_returnsTheSameId() throws Exception {
    mockMvc
        .perform(get("/api/v1/unknown").header("X-Correlation-Id", "demo-1"))
        .andExpect(header().string("X-Correlation-Id", "demo-1"));
  }

  @Test
  void request_withUnsafeCorrelationId_getsANewId() throws Exception {
    mockMvc
        .perform(get("/api/v1/unknown").header("X-Correlation-Id", "a b\tforged"))
        .andExpect(header().string("X-Correlation-Id", matchesPattern("[0-9a-f-]{36}")));
  }

  @Test
  void request_withoutToken_returnsProblemDetail() throws Exception {
    mockMvc
        .perform(get("/api/v1/unknown"))
        .andExpect(status().isUnauthorized())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.errorCode").value("UNAUTHENTICATED"))
        .andExpect(jsonPath("$.instance").value("/api/v1/unknown"))
        .andExpect(jsonPath("$.traceId").isNotEmpty());
  }

  @Test
  void request_toUnknownPath_returnsProblemDetail() throws Exception {
    mockMvc
        .perform(get("/api/v1/unknown").with(jwt()))
        .andExpect(status().isNotFound())
        .andExpect(content().contentType(MediaType.APPLICATION_PROBLEM_JSON))
        .andExpect(jsonPath("$.errorCode").value("RESOURCE_NOT_FOUND"));
  }
}
