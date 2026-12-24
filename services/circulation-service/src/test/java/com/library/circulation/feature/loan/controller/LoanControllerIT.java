package com.library.circulation.feature.loan.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.common.security.Role;
import com.library.circulation.feature.loan.client.MemberApi;
import com.library.circulation.feature.loan.service.LoanBorrowingService;
import com.library.circulation.support.ApiClient;
import com.library.circulation.support.FakeLibraryServices;
import com.library.circulation.support.IntegrationTest;
import java.time.LocalDate;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.circuitbreaker.resilience4j.Resilience4JCircuitBreakerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.web.servlet.ResultActions;

@IntegrationTest
class LoanControllerIT {

  private static final String LOANS = "/api/v1/loans";

  @Autowired private ApiClient api;
  @Autowired private JdbcClient jdbcClient;
  @Autowired private LibraryCalendar calendar;
  @Autowired private LoanBorrowingService loanBorrowingService;
  @Autowired private Resilience4JCircuitBreakerFactory circuitBreakers;

  private final UUID memberId = UUID.randomUUID();
  private final UUID bookId = UUID.randomUUID();

  @BeforeEach
  void closeCircuits() {
    circuitBreakers
        .getCircuitBreakerRegistry()
        .getAllCircuitBreakers()
        .forEach(io.github.resilience4j.circuitbreaker.CircuitBreaker::reset);
  }

  @Test
  void borrow_copyAvailable_createsLoanDueInFourteenDays() throws Exception {
    api.borrow(memberId, bookId, key())
        .andExpect(status().isCreated())
        .andExpect(header().exists("Location"))
        .andExpect(jsonPath("$.data.status").value("BORROWED"))
        .andExpect(jsonPath("$.data.bookTitle").value("Dế Mèn phiêu lưu ký"))
        .andExpect(jsonPath("$.data.copyBarcode").isNotEmpty())
        .andExpect(jsonPath("$.data.dueOn").value(calendar.today().plusDays(14).toString()))
        .andExpect(jsonPath("$.data.isOverdue").value(false));
  }

  @Test
  void borrow_sameKeyTwice_returnsTheFirstLoan() throws Exception {
    String key = key();
    String first = api.read(api.borrow(memberId, bookId, key), "/data/id");

    api.borrow(memberId, bookId, key)
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.data.id").value(first));
    assertThat(countLoans()).isEqualTo(1);
  }

  @Test
  void borrow_sameKeyForAnotherBook_returnsConflict() throws Exception {
    String key = key();
    api.borrow(memberId, bookId, key).andExpect(status().isCreated());

    api.borrow(memberId, UUID.randomUUID(), key)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("IDEMPOTENCY_KEY_REUSED"));
  }

  @Test
  void borrow_sameKeySentTenTimesAtOnce_createsOneLoan() throws Exception {
    String key = key();

    inParallel(10, () -> statusOf(key));

    assertThat(countLoans()).isEqualTo(1);
  }

  @Test
  void borrow_manyRequestsAtOnce_neverExceedsFiveLoans() throws Exception {
    inParallel(12, () -> statusOf(key()));

    assertThat(countLoans()).isEqualTo(5);
    api.borrow(memberId, bookId, key())
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("LOAN_LIMIT_EXCEEDED"));
  }

  @Test
  void borrow_noCopyLeft_rejectsLoanAndRepeatsTheSameAnswer() throws Exception {
    FakeLibraryServices.BOOKS_WITHOUT_COPY.add(bookId);
    String key = key();

    for (int attempt = 0; attempt < 2; attempt++) {
      api.borrow(memberId, bookId, key)
          .andExpect(status().isUnprocessableContent())
          .andExpect(jsonPath("$.errorCode").value("NO_COPY_AVAILABLE"));
    }
    api.get(Role.LIBRARIAN, LOANS + "?memberId={id}", memberId)
        .andExpect(jsonPath("$.data", hasSize(1)))
        .andExpect(jsonPath("$.data[0].status").value("REJECTED"));
  }

  @Test
  void borrow_inventoryDown_staysPendingUntilReconciled() throws Exception {
    FakeLibraryServices.BOOKS_WITH_BROKEN_INVENTORY.add(bookId);
    var result = api.borrow(memberId, bookId, key());
    result.andExpect(status().isAccepted()).andExpect(jsonPath("$.data.status").value("PENDING"));
    UUID id = UUID.fromString(api.read(result, "/data/id"));

    loanBorrowingService.reconcilePending();
    assertStatus(id, "PENDING");

    makePendingLoanStale(id);
    loanBorrowingService.reconcilePending();
    assertStatus(id, "PENDING");

    FakeLibraryServices.BOOKS_WITH_BROKEN_INVENTORY.remove(bookId);
    makePendingLoanStale(id);
    loanBorrowingService.reconcilePending();
    assertStatus(id, "BORROWED");
  }

  @ParameterizedTest
  @CsvSource({"SUSPENDED, 2099-01-01", "CLOSED, 2099-01-01", "ACTIVE, 2020-01-01"})
  void borrow_unusableCard_returnsUnprocessable(String cardStatus, LocalDate expiresOn)
      throws Exception {
    FakeLibraryServices.MEMBERS.put(
        memberId, new MemberApi.Member(memberId, UUID.randomUUID(), cardStatus, expiresOn));

    api.borrow(memberId, bookId, key())
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("MEMBER_CARD_NOT_USABLE"));
  }

  @Test
  void borrow_unknownMemberOrUnavailableBook_returnsUnprocessable() throws Exception {
    UUID unknown = UUID.randomUUID();
    UUID inactive = UUID.randomUUID();
    FakeLibraryServices.UNKNOWN.add(unknown);
    FakeLibraryServices.INACTIVE_BOOKS.add(inactive);

    api.borrow(unknown, bookId, key())
        .andExpect(jsonPath("$.errorCode").value("LOAN_MEMBER_NOT_FOUND"));
    api.borrow(memberId, unknown, key())
        .andExpect(jsonPath("$.errorCode").value("LOAN_BOOK_NOT_AVAILABLE"));
    api.borrow(memberId, inactive, key())
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("LOAN_BOOK_NOT_AVAILABLE"));
  }

  @Test
  void borrow_withoutIdempotencyKey_returnsBadRequest() throws Exception {
    api.post(Role.LIBRARIAN, Map.of("memberId", memberId, "bookId", bookId), LOANS)
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errorCode").value("VALIDATION_FAILED"));
  }

  @Test
  void returnLoan_twice_storesOneMessageAndRejectsTheSecondCall() throws Exception {
    UUID id = borrow();

    api.post(Role.LIBRARIAN, null, LOANS + "/{id}/return", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.status").value("RETURNED"))
        .andExpect(jsonPath("$.data.returnedAt").isNotEmpty());
    api.post(Role.LIBRARIAN, null, LOANS + "/{id}/return", id)
        .andExpect(status().isConflict())
        .andExpect(jsonPath("$.errorCode").value("LOAN_STATUS_CONFLICT"));
    Long messages =
        jdbcClient
            .sql("select count(*) from outbox_events where message_key = ?")
            .param(id.toString())
            .query(Long.class)
            .single();
    assertThat(messages).isEqualTo(1);
  }

  @Test
  void renew_byOwner_extendsDueDateTwiceAtMost() throws Exception {
    UUID id = borrow();
    UUID owner = FakeLibraryServices.MEMBERS.get(memberId).userId();
    LocalDate firstDueOn = calendar.today().plusDays(14);

    renew(owner, id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data.dueOn").value(firstDueOn.plusDays(7).toString()));
    renew(owner, id)
        .andExpect(jsonPath("$.data.dueOn").value(firstDueOn.plusDays(14).toString()))
        .andExpect(jsonPath("$.data.renewalCount").value(2));
    renew(owner, id)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("LOAN_RENEWAL_LIMIT_EXCEEDED"));
    api.get(Role.LIBRARIAN, LOANS + "/{id}/renewals", id)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(2)))
        .andExpect(jsonPath("$.data[0].previousDueOn").value(firstDueOn.toString()))
        .andExpect(jsonPath("$.data[1].renewalNumber").value(2));
  }

  @Test
  void renew_overdueLoanOrBlockedCard_returnsUnprocessable() throws Exception {
    UUID id = borrow();
    setDueOn(id, calendar.today().minusDays(1));
    api.post(Role.LIBRARIAN, null, LOANS + "/{id}/renew", id)
        .andExpect(status().isUnprocessableContent())
        .andExpect(jsonPath("$.errorCode").value("LOAN_OVERDUE"));

    FakeLibraryServices.MEMBERS.put(
        memberId,
        new MemberApi.Member(memberId, UUID.randomUUID(), "SUSPENDED", LocalDate.of(2099, 1, 1)));
    api.post(Role.LIBRARIAN, null, LOANS + "/{id}/renew", id)
        .andExpect(jsonPath("$.errorCode").value("MEMBER_CARD_NOT_USABLE"));
  }

  @Test
  void anyRead_byAnotherReader_hidesTheLoan() throws Exception {
    UUID id = borrow();
    UUID stranger = UUID.randomUUID();

    renew(stranger, id).andExpect(status().isNotFound());
    for (String path : new String[] {"/{id}", "/{id}/renewals"}) {
      api.send(Role.MEMBER, stranger, HttpMethod.GET, null, LOANS + path, id)
          .andExpect(status().isNotFound())
          .andExpect(jsonPath("$.errorCode").value("LOAN_NOT_FOUND"));
    }
    api.send(Role.MEMBER, stranger, HttpMethod.GET, null, LOANS + "?memberId={id}", memberId)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(0)));
    UUID owner = FakeLibraryServices.MEMBERS.get(memberId).userId();
    api.send(Role.MEMBER, owner, HttpMethod.GET, null, LOANS)
        .andExpect(jsonPath("$.data", hasSize(1)));
  }

  @Test
  void search_byOverdueStatusAndDueDate_returnsMatchingLoans() throws Exception {
    UUID overdue = borrow();
    UUID current = borrow();
    LocalDate yesterday = calendar.today().minusDays(1);
    setDueOn(overdue, yesterday);

    expectOnly(overdue, "&overdue=true");
    expectOnly(current, "&overdue=false&status=BORROWED");
    expectOnly(overdue, "&dueFrom=" + yesterday + "&dueTo=" + yesterday.plusDays(1));
    api.get(Role.LIBRARIAN, LOANS + "?memberId={id}&dueTo=" + yesterday, memberId)
        .andExpect(jsonPath("$.data", hasSize(0)));
  }

  private void expectOnly(UUID id, String filter) throws Exception {
    api.get(Role.LIBRARIAN, LOANS + "?memberId={id}" + filter, memberId)
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.data", hasSize(1)))
        .andExpect(jsonPath("$.data[0].id").value(id.toString()));
  }

  private ResultActions renew(UUID userId, UUID id) throws Exception {
    return api.send(Role.MEMBER, userId, HttpMethod.POST, null, LOANS + "/{id}/renew", id);
  }

  private UUID borrow() throws Exception {
    return UUID.fromString(
        api.read(api.borrow(memberId, bookId, key()).andExpect(status().isCreated()), "/data/id"));
  }

  private int statusOf(String key) throws Exception {
    return api.borrow(memberId, bookId, key).andReturn().getResponse().getStatus();
  }

  private void assertStatus(UUID id, String expected) throws Exception {
    api.get(Role.LIBRARIAN, LOANS + "/{id}", id)
        .andExpect(jsonPath("$.data.status").value(expected));
  }

  private long countLoans() {
    return jdbcClient
        .sql("select count(*) from loans where member_id = ?")
        .param(memberId)
        .query(Long.class)
        .single();
  }

  private void setDueOn(UUID id, LocalDate dueOn) {
    jdbcClient.sql("update loans set due_on = ? where id = ?").params(dueOn, id).update();
  }

  private void makePendingLoanStale(UUID id) {
    jdbcClient
        .sql("update loans set updated_at = updated_at - interval '1 minute' where id = ?")
        .param(id)
        .update();
  }

  private static void inParallel(int times, Callable<Integer> request) throws Exception {
    try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
      for (var result : executor.invokeAll(Collections.nCopies(times, request))) {
        assertThat(result.get()).isIn(201, 202, 422);
      }
    }
  }

  private static String key() {
    return UUID.randomUUID().toString();
  }
}
