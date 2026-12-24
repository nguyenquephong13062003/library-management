package com.library.inventory.feature.bookcopy.entity;

import com.library.inventory.common.exception.BusinessException;
import com.library.inventory.common.persistence.BaseEntity;
import com.library.inventory.feature.bookcopy.exception.BookCopyErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "book_copies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookCopy extends BaseEntity {

  @Column(nullable = false, updatable = false)
  private UUID bookId;

  @Column(nullable = false, updatable = false, length = 50)
  private String barcode;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private BookCopyStatus status;

  public static BookCopy create(UUID bookId, String barcode) {
    BookCopy copy = new BookCopy();
    copy.bookId = bookId;
    copy.barcode = barcode;
    copy.status = BookCopyStatus.AVAILABLE;
    return copy;
  }

  public void lend() {
    change(EnumSet.of(BookCopyStatus.AVAILABLE), BookCopyStatus.ON_LOAN);
  }

  public void takeBack() {
    change(EnumSet.of(BookCopyStatus.ON_LOAN), BookCopyStatus.AVAILABLE);
  }

  public void markDamaged() {
    change(EnumSet.of(BookCopyStatus.AVAILABLE), BookCopyStatus.DAMAGED);
  }

  public void markRepaired() {
    change(EnumSet.of(BookCopyStatus.DAMAGED), BookCopyStatus.AVAILABLE);
  }

  public void markLost() {
    change(EnumSet.of(BookCopyStatus.AVAILABLE, BookCopyStatus.DAMAGED), BookCopyStatus.LOST);
  }

  private void change(Set<BookCopyStatus> allowedFrom, BookCopyStatus next) {
    if (!allowedFrom.contains(status)) {
      throw new BusinessException(BookCopyErrorCode.BOOK_COPY_STATUS_CONFLICT);
    }
    status = next;
  }
}
