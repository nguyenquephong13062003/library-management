package com.library.fine.feature.fine.entity;

import com.library.fine.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A calculated fine. It keeps the rate that was applied, so later rate changes do not alter it. */
@Entity
@Table(name = "fines")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Fine extends BaseEntity {

  @Column(nullable = false, updatable = false)
  private UUID loanId;

  @Column(nullable = false, updatable = false)
  private UUID memberId;

  @Column(nullable = false, updatable = false)
  private UUID memberUserId;

  @Column(nullable = false, updatable = false, length = 300)
  private String bookTitle;

  @Column(nullable = false, updatable = false)
  private LocalDate dueOn;

  @Column(nullable = false, updatable = false)
  private LocalDate returnedOn;

  @Column(nullable = false, updatable = false)
  private int daysLate;

  @Column(nullable = false, updatable = false)
  private UUID finePolicyId;

  @Column(nullable = false, updatable = false, precision = 19, scale = 2)
  private BigDecimal dailyRate;

  @Column(nullable = false, updatable = false, precision = 19, scale = 2)
  private BigDecimal amount;

  public static Fine calculate(ReturnedLoan loan, FinePolicy policy) {
    Fine fine = new Fine();
    fine.loanId = loan.loanId();
    fine.memberId = loan.memberId();
    fine.memberUserId = loan.memberUserId();
    fine.bookTitle = loan.bookTitle();
    fine.dueOn = loan.dueOn();
    fine.returnedOn = loan.returnedOn();
    fine.daysLate = Math.toIntExact(ChronoUnit.DAYS.between(loan.dueOn(), loan.returnedOn()));
    fine.finePolicyId = policy.getId();
    fine.dailyRate = policy.getDailyRate();
    fine.amount = policy.getDailyRate().multiply(BigDecimal.valueOf(fine.daysLate));
    return fine;
  }
}
