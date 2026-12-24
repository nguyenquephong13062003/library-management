package com.library.fine.feature.fine.entity;

import com.library.fine.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** The daily rate in VND for returns on days in [validFrom, validTo). */
@Entity
@Table(name = "fine_policies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class FinePolicy extends BaseEntity {

  @Column(nullable = false, updatable = false, precision = 19, scale = 2)
  private BigDecimal dailyRate;

  @Column(nullable = false, updatable = false)
  private LocalDate validFrom;

  private LocalDate validTo;

  public static FinePolicy startingOn(LocalDate validFrom, BigDecimal dailyRate) {
    FinePolicy policy = new FinePolicy();
    policy.validFrom = validFrom;
    policy.dailyRate = dailyRate;
    return policy;
  }

  public void endOn(LocalDate firstDayOfNextPolicy) {
    validTo = firstDayOfNextPolicy;
  }
}
