package com.library.circulation.feature.loan.entity;

import com.library.circulation.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "loan_renewals")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class LoanRenewal extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "loan_id", nullable = false, updatable = false)
  private Loan loan;

  @Column(nullable = false, updatable = false)
  private int renewalNumber;

  @Column(nullable = false, updatable = false)
  private LocalDate previousDueOn;

  @Column(nullable = false, updatable = false)
  private LocalDate newDueOn;

  @Column(nullable = false, updatable = false)
  private UUID renewedBy;

  static LoanRenewal create(
      Loan loan, int number, LocalDate previousDueOn, LocalDate newDueOn, UUID renewedBy) {
    LoanRenewal renewal = new LoanRenewal();
    renewal.loan = loan;
    renewal.renewalNumber = number;
    renewal.previousDueOn = previousDueOn;
    renewal.newDueOn = newDueOn;
    renewal.renewedBy = renewedBy;
    return renewal;
  }
}
