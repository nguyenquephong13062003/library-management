package com.library.catalog.feature.author.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.catalog.common.security.Role;
import com.library.catalog.support.ApiClient;
import com.library.catalog.support.IntegrationTest;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class AuthorControllerIT {

  private static final String AUTHORS = "/api/v1/authors";

  private final ApiClient api;

  AuthorControllerIT(@Autowired ApiClient api) {
    this.api = api;
  }

  @Test
  void create_thenSearch_findsAuthorWithoutAccents() throws Exception {
    create("Vũ Trọng Phụng");

    api.get(Role.MEMBER, AUTHORS + "?q=vu trong")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(1)))
        .andExpect(jsonPath("$.data[0].fullName").value("Vũ Trọng Phụng"));
  }

  @Test
  void create_blankName_returnsBadRequest() throws Exception {
    api.post(Role.LIBRARIAN, Map.of("fullName", ""), AUTHORS)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("fullName"));
  }

  @Test
  void update_existingAuthor_changesNameAndVersion() throws Exception {
    String id = create("Tên cũ");

    api.put(Role.LIBRARIAN, Map.of("fullName", "Tên mới", "version", 0), AUTHORS + "/{id}", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.fullName").value("Tên mới"))
        .andExpect(jsonPath("$.data.version").value(1));
  }

  @Test
  void delete_authorWithoutBooks_removesAuthor() throws Exception {
    String id = create("Tạm");

    api.delete(Role.LIBRARIAN, AUTHORS + "/{id}", id).andExpect(status().isNoContent());
    api.get(Role.LIBRARIAN, AUTHORS + "/{id}", id)
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("AUTHOR_NOT_FOUND"));
  }

  @Test
  void delete_authorWithBooks_returnsConflict() throws Exception {
    String author = create("Có sách");
    String code = UUID.randomUUID().toString().replace("-", "").toUpperCase();
    String category =
        api.read(
            api.post(
                Role.LIBRARIAN,
                Map.of("code", code, "name", "Thể loại", "sortOrder", 0),
                "/api/v1/categories"),
            "/data/id");
    api.post(
            Role.LIBRARIAN,
            Map.of("title", "Sách", "authorIds", List.of(author), "categoryIds", List.of(category)),
            "/api/v1/books")
        .andExpect(status().isCreated());

    api.delete(Role.LIBRARIAN, AUTHORS + "/{id}", author)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("AUTHOR_IN_USE"));
  }

  private String create(String name) throws Exception {
    return api.read(
        api.post(Role.LIBRARIAN, Map.of("fullName", name), AUTHORS).andExpect(status().isCreated()),
        "/data/id");
  }
}
