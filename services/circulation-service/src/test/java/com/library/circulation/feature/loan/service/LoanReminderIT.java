package com.library.circulation.feature.loan.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.support.ApiClient;
import com.library.circulation.support.IntegrationTest;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.simple.JdbcClient;

@IntegrationTest
class LoanReminderIT {

  private static final String DUE_SOON = "circulation.loan.due-soon.v1";
  private static final String OVERDUE = "circulation.loan.overdue.v1";

  @Autowired private ApiClient api;
  @Autowired private JdbcClient jdbcClient;
  @Autowired private LibraryCalendar calendar;
  @Autowired private LoanReminderService loanReminderService;

  @Test
  void announce_repeatedRuns_sendsOneMessagePerDueDate() throws Exception {
    LocalDate today = calendar.today();
    UUID dueInThreeDays = loanDueOn(today.plusDays(3));
    UUID dueInTwoDays = loanDueOn(today.plusDays(2));
    UUID dueToday = loanDueOn(today);
    UUID overdue = loanDueOn(today.minusDays(1));

    runAll();
    runAll();

    assertThat(topics(dueInThreeDays)).isEmpty();
    assertThat(topics(dueInTwoDays)).containsExactly(DUE_SOON);
    assertThat(topics(dueToday)).containsExactly(DUE_SOON);
    assertThat(topics(overdue)).containsExactly(OVERDUE);
  }

  @Test
  void announce_afterRenewal_remindsAgainForTheNewDate() throws Exception {
    UUID loan = loanDueOn(calendar.today().plusDays(1));
    runAll();

    setDueOn(loan, calendar.today().plusDays(2));
    runAll();

    assertThat(topics(loan)).containsExactly(DUE_SOON, DUE_SOON);
  }

  private void runAll() {
    while (loanReminderService.announceDueSoon() + loanReminderService.announceOverdue() > 0) {
      assertThat(loanReminderService).isNotNull();
    }
  }

  private UUID loanDueOn(LocalDate dueOn) throws Exception {
    UUID id =
        UUID.fromString(
            api.read(
                api.borrow(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID().toString()),
                "/data/id"));
    setDueOn(id, dueOn);
    return id;
  }

  private void setDueOn(UUID id, LocalDate dueOn) {
    jdbcClient.sql("update loans set due_on = ? where id = ?").params(dueOn, id).update();
  }

  private List<String> topics(UUID loanId) {
    return jdbcClient
        .sql("select topic from outbox_events where message_key = ? order by id")
        .param(loanId.toString())
        .query(String.class)
        .list();
  }
}
