package com.library.circulation.feature.loan.entity;

import com.library.circulation.common.exception.BusinessException;
import com.library.circulation.common.persistence.BaseEntity;
import com.library.circulation.feature.loan.exception.LoanErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** One reader borrowing one copy. */
@Entity
@Table(name = "loans")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Loan extends BaseEntity {

  @Column(nullable = false, updatable = false)
  private UUID memberId;

  @Column(nullable = false, updatable = false)
  private UUID memberUserId;

  @Column(nullable = false, updatable = false)
  private UUID bookId;

  @Column(nullable = false, updatable = false, length = 300)
  private String bookTitle;

  private UUID bookCopyId;

  @Column(length = 50)
  private String copyBarcode;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private LoanStatus status;

  @Column(length = 50)
  private String rejectionReason;

  private Instant borrowedAt;

  private LocalDate dueOn;

  private Instant returnedAt;

  @Column(nullable = false)
  private int renewalCount;

  private LocalDate dueSoonNotifiedOn;

  private LocalDate overdueNotifiedOn;

  public static Loan open(UUID memberId, UUID memberUserId, UUID bookId, String bookTitle) {
    Loan loan = new Loan();
    loan.memberId = memberId;
    loan.memberUserId = memberUserId;
    loan.bookId = bookId;
    loan.bookTitle = bookTitle;
    loan.status = LoanStatus.PENDING;
    return loan;
  }

  public boolean isPending() {
    return status == LoanStatus.PENDING;
  }

  public boolean isOverdue(LocalDate today) {
    return status == LoanStatus.BORROWED && dueOn.isBefore(today);
  }

  public void confirm(UUID copyId, String barcode, Instant now, LocalDate firstDueOn) {
    requireStatus(LoanStatus.PENDING);
    bookCopyId = copyId;
    copyBarcode = barcode;
    borrowedAt = now;
    dueOn = firstDueOn;
    status = LoanStatus.BORROWED;
  }

  public void reject(LoanErrorCode reason) {
    requireStatus(LoanStatus.PENDING);
    rejectionReason = reason.name();
    status = LoanStatus.REJECTED;
  }

  public void markReturned(Instant now) {
    requireStatus(LoanStatus.BORROWED);
    returnedAt = now;
    status = LoanStatus.RETURNED;
  }

  /** Extends the current due date, not today, so an early renewal loses no days. */
  public LoanRenewal renew(LocalDate today, int maxRenewals, int renewalDays, UUID renewedBy) {
    requireStatus(LoanStatus.BORROWED);
    if (isOverdue(today)) {
      throw new BusinessException(LoanErrorCode.LOAN_OVERDUE);
    }
    if (renewalCount >= maxRenewals) {
      throw new BusinessException(LoanErrorCode.LOAN_RENEWAL_LIMIT_EXCEEDED);
    }
    LocalDate previousDueOn = dueOn;
    dueOn = previousDueOn.plusDays(renewalDays);
    renewalCount++;
    return LoanRenewal.create(this, renewalCount, previousDueOn, dueOn, renewedBy);
  }

  public void markDueSoonNotified() {
    dueSoonNotifiedOn = dueOn;
  }

  public void markOverdueNotified() {
    overdueNotifiedOn = dueOn;
  }

  private void requireStatus(LoanStatus expected) {
    if (status != expected) {
      throw new BusinessException(LoanErrorCode.LOAN_STATUS_CONFLICT);
    }
  }
}
