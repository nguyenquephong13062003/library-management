package com.library.inventory.feature.bookcopy.repository;

import com.library.inventory.feature.bookcopy.dto.BookAvailabilityResponse;
import com.library.inventory.feature.bookcopy.entity.BookCopy;
import com.library.inventory.feature.bookcopy.entity.BookCopyStatus;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface BookCopyRepository
    extends JpaRepository<BookCopy, UUID>, JpaSpecificationExecutor<BookCopy> {

  boolean existsByBarcode(String barcode);

  @Query(
      """
      select new com.library.inventory.feature.bookcopy.dto.BookAvailabilityResponse(
          :bookId,
          count(c),
          count(case when c.status = AVAILABLE then 1 end))
      from BookCopy c
      where c.bookId = :bookId and c.status <> LOST
      """)
  BookAvailabilityResponse countAvailability(UUID bookId);

  /** Locks a free copy and skips copies that another borrower is taking right now. */
  @Query(
      value =
          """
          select * from book_copies
          where book_id = :bookId and status = 'AVAILABLE'
          order by barcode limit 1
          for update skip locked
          """,
      nativeQuery = true)
  Optional<BookCopy> lockFreeCopy(UUID bookId);

  /** Same, but waits for the other borrower, who may still fail and leave the copy free. */
  @Query(
      value =
          """
          select * from book_copies
          where book_id = :bookId and status = 'AVAILABLE'
          order by barcode limit 1
          for update
          """,
      nativeQuery = true)
  Optional<BookCopy> waitForFreeCopy(UUID bookId);

  static Specification<BookCopy> hasBook(UUID bookId) {
    return (root, query, builder) -> builder.equal(root.get("bookId"), bookId);
  }

  static Specification<BookCopy> hasBarcode(String barcode) {
    return (root, query, builder) -> builder.equal(root.get("barcode"), barcode);
  }

  static Specification<BookCopy> hasStatus(Collection<BookCopyStatus> statuses) {
    return (root, query, builder) -> root.get("status").in(statuses);
  }
}
