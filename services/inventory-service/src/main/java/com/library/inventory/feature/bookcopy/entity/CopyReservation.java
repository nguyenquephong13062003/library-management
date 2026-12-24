package com.library.inventory.feature.bookcopy.entity;

import com.library.inventory.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Ties one copy to one loan. The database allows a single HELD reservation per copy. */
@Entity
@Table(name = "copy_reservations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class CopyReservation extends BaseEntity {

  @Column(nullable = false, updatable = false)
  private UUID loanId;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "book_copy_id", nullable = false, updatable = false)
  private BookCopy bookCopy;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private ReservationStatus status;

  private Instant releasedAt;

  public static CopyReservation hold(UUID loanId, BookCopy bookCopy) {
    bookCopy.lend();
    CopyReservation reservation = new CopyReservation();
    reservation.loanId = loanId;
    reservation.bookCopy = bookCopy;
    reservation.status = ReservationStatus.HELD;
    return reservation;
  }

  public boolean isHeld() {
    return status == ReservationStatus.HELD;
  }

  public void release(Instant now) {
    bookCopy.takeBack();
    status = ReservationStatus.RELEASED;
    releasedAt = now;
  }
}
