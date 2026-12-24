package com.library.catalog.feature.category.controller;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.catalog.common.security.Role;
import com.library.catalog.support.ApiClient;
import com.library.catalog.support.IntegrationTest;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

@IntegrationTest
class CategoryControllerIT {

  private static final String CATEGORIES = "/api/v1/categories";

  private final ApiClient api;

  CategoryControllerIT(@Autowired ApiClient api) {
    this.api = api;
  }

  @Test
  void create_duplicateCode_returnsConflict() throws Exception {
    String code = code();
    create(code);

    api.post(Role.ADMIN, Map.of("code", code, "name", "Khác", "sortOrder", 0), CATEGORIES)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("CATEGORY_CODE_EXISTS"));
  }

  @Test
  void create_lowercaseCode_returnsBadRequest() throws Exception {
    api.post(Role.ADMIN, Map.of("code", "van-hoc", "name", "Văn học", "sortOrder", 0), CATEGORIES)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value("code"));
  }

  @Test
  void update_retireCategory_keepsItOutOfActiveList() throws Exception {
    String id = create(code());

    api.put(
            Role.LIBRARIAN,
            Map.of("name", "Ngừng dùng", "sortOrder", 5, "isActive", false, "version", 0),
            CATEGORIES + "/{id}",
            id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.isActive").value(false));
    api.get(Role.MEMBER, CATEGORIES + "?isActive=true&size=100")
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[*].isActive", everyItem(is(true))));
  }

  @Test
  void getById_unknownCategory_returnsNotFound() throws Exception {
    api.get(Role.MEMBER, CATEGORIES + "/{id}", UUID.randomUUID())
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("CATEGORY_NOT_FOUND"));
  }

  private String create(String code) throws Exception {
    return api.read(
        api.post(Role.ADMIN, Map.of("code", code, "name", "Thể loại", "sortOrder", 0), CATEGORIES)
            .andExpect(status().isCreated()),
        "/data/id");
  }

  private static String code() {
    return UUID.randomUUID().toString().replace("-", "").toUpperCase();
  }
}
