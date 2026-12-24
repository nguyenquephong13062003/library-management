package com.library.circulation.feature.loan.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.library.circulation.common.exception.BusinessException;
import com.library.circulation.feature.loan.exception.LoanErrorCode;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoanTest {

  private static final Instant NOW = Instant.parse("2026-12-01T03:00:00Z");
  private static final LocalDate DUE_ON = LocalDate.of(2026, 12, 15);
  private static final UUID USER = UUID.randomUUID();

  private final Loan loan = Loan.open(UUID.randomUUID(), USER, UUID.randomUUID(), "Sách");

  @BeforeEach
  void confirm() {
    loan.confirm(UUID.randomUUID(), "BC-1", NOW, DUE_ON);
  }

  @Test
  void isOverdue_onDueDate_isFalseUntilTheNextDay() {
    assertThat(loan.isOverdue(DUE_ON)).isFalse();
    assertThat(loan.isOverdue(DUE_ON.plusDays(1))).isTrue();
  }

  @Test
  void isOverdue_returnedLoan_isFalse() {
    loan.markReturned(NOW);

    assertThat(loan.isOverdue(DUE_ON.plusDays(30))).isFalse();
  }

  @Test
  void renew_early_countsFromTheDueDateAndNotFromToday() {
    LoanRenewal renewal = loan.renew(LocalDate.of(2026, 12, 2), 2, 7, USER);

    assertThat(loan.getDueOn()).isEqualTo(LocalDate.of(2026, 12, 22));
    assertThat(renewal.getPreviousDueOn()).isEqualTo(DUE_ON);
  }

  @Test
  void renew_onDueDate_isStillAllowed() {
    loan.renew(DUE_ON, 2, 7, USER);

    assertThat(loan.getRenewalCount()).isEqualTo(1);
  }

  @Test
  void renew_dayAfterDueDate_isRejected() {
    assertThatThrownBy(() -> loan.renew(DUE_ON.plusDays(1), 2, 7, USER))
        .isInstanceOfSatisfying(
            BusinessException.class,
            ex -> assertThat(ex.getErrorCode()).isEqualTo(LoanErrorCode.LOAN_OVERDUE));
  }
}
