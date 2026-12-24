package com.library.inventory.feature.bookcopy.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.inventory.common.security.Role;
import com.library.inventory.feature.bookcopy.client.CatalogApi;
import com.library.inventory.support.ApiClient;
import com.library.inventory.support.IntegrationTest;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

@IntegrationTest
class BookCopyControllerIT {

  private static final String COPIES = "/api/v1/book-copies";

  private final ApiClient api;
  private final CatalogApi catalogApi;
  private final UUID bookId = UUID.randomUUID();

  BookCopyControllerIT(@Autowired ApiClient api, @Autowired CatalogApi catalogApi) {
    this.api = api;
    this.catalogApi = catalogApi;
  }

  @Test
  void create_knownBook_addsAvailableCopy() throws Exception {
    create();
    create();

    api.get(Role.MEMBER, COPIES + "/availability?bookId={id}", bookId)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.totalCopies").value(2))
        .andExpect(jsonPath("$.data.availableCopies").value(2));
  }

  @Test
  void create_duplicateBarcode_returnsConflict() throws Exception {
    Map<String, Object> body = Map.of("bookId", bookId, "barcode", "BC-" + UUID.randomUUID());
    api.post(Role.LIBRARIAN, body, COPIES).andExpect(status().isCreated());

    api.post(Role.LIBRARIAN, body, COPIES)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("BOOK_COPY_BARCODE_EXISTS"));
  }

  @Test
  void create_unknownBook_returnsUnprocessable() throws Exception {
    given(catalogApi.getBook(any()))
        .willThrow(
            HttpClientErrorException.create(
                HttpStatus.NOT_FOUND,
                "Not Found",
                HttpHeaders.EMPTY,
                new byte[0],
                StandardCharsets.UTF_8));

    api.post(Role.LIBRARIAN, Map.of("bookId", bookId, "barcode", "X1"), COPIES)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("BOOK_COPY_BOOK_INVALID"));
  }

  @Test
  void create_catalogDown_returnsServiceUnavailable() throws Exception {
    given(catalogApi.getBook(any())).willThrow(new ResourceAccessException("refused"));

    api.post(Role.LIBRARIAN, Map.of("bookId", bookId, "barcode", "X2"), COPIES)
        .andExpect(status().isServiceUnavailable())
        .andExpect(jsonPath("$.errorCode").value("DEPENDENCY_UNAVAILABLE"));
  }

  @Test
  void create_blankBarcode_returnsBadRequest() throws Exception {
    api.post(Role.LIBRARIAN, Map.of("bookId", bookId, "barcode", ""), COPIES)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("barcode"));
  }

  @Test
  void condition_damagedThenRepairedThenLost_followsAllowedOrder() throws Exception {
    String id = create();

    action(id, "mark-repaired").andExpect(status().isConflict());
    action(id, "mark-damaged").andExpect(jsonPath("$.data.status").value("DAMAGED"));
    api.get(Role.MEMBER, COPIES + "/availability?bookId={id}", bookId)
        .andExpect(jsonPath("$.data.totalCopies").value(1))
        .andExpect(jsonPath("$.data.availableCopies").value(0));
    action(id, "mark-repaired").andExpect(jsonPath("$.data.status").value("AVAILABLE"));
    action(id, "mark-lost").andExpect(jsonPath("$.data.status").value("LOST"));
    action(id, "mark-repaired")
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("BOOK_COPY_STATUS_CONFLICT"));
  }

  @Test
  void search_byBookAndStatus_returnsMatchingCopies() throws Exception {
    String damaged = create();
    create();
    action(damaged, "mark-damaged");

    api.get(Role.LIBRARIAN, COPIES + "?bookId={id}&status=DAMAGED&status=LOST", bookId)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(1)))
        .andExpect(jsonPath("$.data[0].id").value(damaged));
  }

  @Test
  void getById_unknownCopy_returnsNotFound() throws Exception {
    api.get(Role.LIBRARIAN, COPIES + "/{id}", UUID.randomUUID())
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("BOOK_COPY_NOT_FOUND"));
  }

  private ResultActions action(String id, String action) throws Exception {
    return api.post(Role.LIBRARIAN, null, COPIES + "/{id}/" + action, id);
  }

  private String create() throws Exception {
    return api.read(
        api.post(
                Role.LIBRARIAN,
                Map.of("bookId", bookId, "barcode", "BC-" + UUID.randomUUID()),
                COPIES)
            .andExpect(status().isCreated()),
        "/data/id");
  }
}
