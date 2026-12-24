package com.library.catalog.feature.book.controller;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.catalog.common.security.Role;
import com.library.catalog.support.ApiClient;
import com.library.catalog.support.IntegrationTest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class BookControllerIT {

  private static final String BOOKS = "/api/v1/books";

  private final ApiClient api;
  private String authorId;
  private String categoryId;

  BookControllerIT(@Autowired ApiClient api) {
    this.api = api;
  }

  @BeforeEach
  void createReferences() throws Exception {
    authorId = newAuthor("Nguyễn Nhật Ánh");
    categoryId =
        api.read(
            api.post(
                Role.LIBRARIAN,
                Map.of("code", unique().toUpperCase(), "name", "Văn học", "sortOrder", 1),
                "/api/v1/categories"),
            "/data/id");
  }

  @Test
  void create_validBook_returnsCreatedBook() throws Exception {
    String isbn = isbn();

    api.post(Role.LIBRARIAN, book("Mắt biếc", isbn), BOOKS)
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.data.title").value("Mắt biếc"))
        .andExpect(jsonPath("$.data.isbn").value(isbn))
        .andExpect(jsonPath("$.data.authors[0].name").value("Nguyễn Nhật Ánh"))
        .andExpect(jsonPath("$.data.categories[0].name").value("Văn học"))
        .andExpect(jsonPath("$.data.isActive").value(true));
  }

  @Test
  void create_blankTitleAndNoAuthor_reportsEachField() throws Exception {
    Map<String, Object> body = book(" ", isbn());
    body.put("authorIds", List.of());

    api.post(Role.LIBRARIAN, body, BOOKS)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"))
        .andExpect(jsonPath("$.errors[*].field", containsInAnyOrder("title", "authorIds")));
  }

  @Test
  void create_duplicateIsbn_returnsConflict() throws Exception {
    String isbn = isbn();
    api.post(Role.LIBRARIAN, book("Cuốn một", isbn), BOOKS).andExpect(status().isCreated());

    api.post(Role.LIBRARIAN, book("Cuốn hai", isbn), BOOKS)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("BOOK_ISBN_EXISTS"));
  }

  @Test
  void create_unknownAuthor_returnsUnprocessable() throws Exception {
    Map<String, Object> body = book("Sách", isbn());
    body.put("authorIds", List.of(UUID.randomUUID()));

    api.post(Role.LIBRARIAN, body, BOOKS)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("BOOK_REFERENCE_INVALID"));
  }

  @Test
  void create_retiredCategory_returnsUnprocessable() throws Exception {
    retireCategory();

    api.post(Role.LIBRARIAN, book("Sách", isbn()), BOOKS)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("BOOK_REFERENCE_INVALID"));
  }

  @Test
  void update_bookWhoseCategoryWasRetired_isStillAllowed() throws Exception {
    String isbn = isbn();
    ResultActions created = api.post(Role.LIBRARIAN, book("Bản cũ", isbn), BOOKS);
    retireCategory();
    Map<String, Object> body = book("Bản mới", isbn);
    body.put("version", 0);

    api.put(Role.LIBRARIAN, body, BOOKS + "/{id}", api.read(created, "/data/id"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.title").value("Bản mới"))
        .andExpect(jsonPath("$.data.version").value(1));
  }

  @Test
  void update_onlyAuthorsChanged_replacesAuthorsAndRaisesVersion() throws Exception {
    String isbn = isbn();
    String id = api.read(api.post(Role.LIBRARIAN, book("Sách", isbn), BOOKS), "/data/id");
    Map<String, Object> body = book("Sách", isbn);
    body.put("authorIds", List.of(newAuthor("Tô Hoài")));
    body.put("version", 0);

    api.put(Role.LIBRARIAN, body, BOOKS + "/{id}", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.authors", hasSize(1)))
        .andExpect(jsonPath("$.data.authors[0].name").value("Tô Hoài"))
        .andExpect(jsonPath("$.data.version").value(1));
  }

  @Test
  void update_staleVersion_returnsConflict() throws Exception {
    String id = api.read(api.post(Role.LIBRARIAN, book("Sách", isbn()), BOOKS), "/data/id");
    Map<String, Object> body = book("Sách sửa", isbn());
    body.put("version", 7);

    api.put(Role.LIBRARIAN, body, BOOKS + "/{id}", id)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("VERSION_CONFLICT"));
  }

  @Test
  void deactivate_twice_secondCallReturnsConflict() throws Exception {
    String id = api.read(api.post(Role.LIBRARIAN, book("Sách", isbn()), BOOKS), "/data/id");

    api.post(Role.LIBRARIAN, null, BOOKS + "/{id}/deactivate", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.isActive").value(false));
    api.post(Role.LIBRARIAN, null, BOOKS + "/{id}/deactivate", id)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("BOOK_ALREADY_INACTIVE"));
    api.post(Role.LIBRARIAN, null, BOOKS + "/{id}/activate", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.isActive").value(true));
  }

  @Test
  void getById_unknownBook_returnsNotFound() throws Exception {
    api.get(Role.MEMBER, BOOKS + "/{id}", UUID.randomUUID())
        .andExpect(status().isNotFound())
        .andExpect(jsonPath("$.errorCode").value("BOOK_NOT_FOUND"));
  }

  @Test
  void getById_malformedId_returnsBadRequest() throws Exception {
    api.get(Role.MEMBER, BOOKS + "/not-a-uuid")
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
  }

  @ParameterizedTest
  @ValueSource(strings = {"dat rung phuong nam", "ĐẤT RỪNG", "doan gioi"})
  void search_byTitleOrAuthor_ignoresCaseAndAccents(String text) throws Exception {
    String author = newAuthor("Đoàn Giỏi");
    Map<String, Object> body = book("Đất rừng phương Nam", isbn());
    body.put("authorIds", List.of(author));
    api.post(Role.LIBRARIAN, body, BOOKS).andExpect(status().isCreated());

    api.get(Role.MEMBER, BOOKS + "?q={q}&authorId={author}", text, author)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(1)))
        .andExpect(jsonPath("$.data[0].title").value("Đất rừng phương Nam"))
        .andExpect(jsonPath("$.data[0].authors[0].name").value("Đoàn Giỏi"));
  }

  @Test
  void search_withWildcardCharacter_treatsItAsText() throws Exception {
    api.post(Role.LIBRARIAN, book("Bình thường", isbn()), BOOKS).andExpect(status().isCreated());

    api.get(Role.MEMBER, BOOKS + "?q={q}&categoryId={category}", "%", categoryId)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(0)));
  }

  @Test
  void search_byIsbnCategoryAndState_returnsMatchingPage() throws Exception {
    String isbn = isbn();
    api.post(Role.LIBRARIAN, book("Sách A", isbn), BOOKS).andExpect(status().isCreated());
    api.post(Role.LIBRARIAN, book("Sách B", isbn()), BOOKS).andExpect(status().isCreated());

    api.get(
            Role.MEMBER,
            BOOKS + "?categoryId={category}&isActive=true&size=1&sort=title,desc",
            categoryId)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data[0].title").value("Sách B"))
        .andExpect(jsonPath("$.meta.totalElements").value(2))
        .andExpect(jsonPath("$.meta.totalPages").value(2));
    api.get(Role.MEMBER, BOOKS + "?q={isbn}", isbn).andExpect(jsonPath("$.data", hasSize(1)));
  }

  @ParameterizedTest
  @ValueSource(strings = {"size=101", "page=-1", "sort=isbn", "authorId=abc"})
  void search_withInvalidParameter_namesTheField(String query) throws Exception {
    api.get(Role.MEMBER, BOOKS + "?" + query)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].field").value(query.substring(0, query.indexOf('='))));
  }

  private Map<String, Object> book(String title, String isbn) {
    return new HashMap<>(
        Map.of(
            "title",
            title,
            "isbn",
            isbn,
            "authorIds",
            List.of(authorId),
            "categoryIds",
            List.of(categoryId)));
  }

  private String newAuthor(String name) throws Exception {
    return api.read(
        api.post(Role.LIBRARIAN, Map.of("fullName", name), "/api/v1/authors"), "/data/id");
  }

  private void retireCategory() throws Exception {
    api.put(
            Role.LIBRARIAN,
            Map.of("name", "Văn học", "sortOrder", 1, "isActive", false, "version", 0),
            "/api/v1/categories/{id}",
            categoryId)
        .andExpect(status().isOk());
  }

  private static String unique() {
    return UUID.randomUUID().toString().replace("-", "");
  }

  private static String isbn() {
    return "978%010d".formatted(Math.floorMod(UUID.randomUUID().hashCode(), 1_000_000_000L));
  }
}
