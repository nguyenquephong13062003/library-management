package com.library.circulation.feature.loan.entity;

public enum LoanStatus {
  /** Waiting for inventory-service to hold a copy. */
  PENDING,
  BORROWED,
  RETURNED,
  /** No copy was free. */
  REJECTED
}
