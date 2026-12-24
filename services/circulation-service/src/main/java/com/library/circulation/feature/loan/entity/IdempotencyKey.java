package com.library.circulation.feature.loan.entity;

import com.library.circulation.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Links a client's Idempotency-Key to the loan that its first request created. */
@Entity
@Table(name = "idempotency_keys")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class IdempotencyKey extends BaseEntity {

  @Column(nullable = false, updatable = false)
  private UUID userId;

  @Column(name = "idempotency_key", nullable = false, updatable = false, length = 100)
  private String key;

  @Column(nullable = false, updatable = false, length = 64)
  private String requestHash;

  @Column(nullable = false, updatable = false)
  private UUID loanId;

  public static IdempotencyKey create(UUID userId, String key, String requestHash, UUID loanId) {
    IdempotencyKey idempotencyKey = new IdempotencyKey();
    idempotencyKey.userId = userId;
    idempotencyKey.key = key;
    idempotencyKey.requestHash = requestHash;
    idempotencyKey.loanId = loanId;
    return idempotencyKey;
  }
}
