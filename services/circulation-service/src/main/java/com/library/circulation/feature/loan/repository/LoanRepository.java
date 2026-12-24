package com.library.circulation.feature.loan.repository;

import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.entity.LoanStatus;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface LoanRepository extends JpaRepository<Loan, UUID>, JpaSpecificationExecutor<Loan> {

  Optional<Loan> findByIdAndMemberUserId(UUID id, UUID memberUserId);

  long countByMemberIdAndStatusIn(UUID memberId, Collection<LoanStatus> statuses);

  /**
   * Queues borrowing requests of one reader until the transaction ends. Without it, two requests at
   * the same moment would both count the same number of active loans.
   */
  @Query(
      value = "select 1 from pg_advisory_xact_lock(hashtextextended(cast(:memberId as text), 0))",
      nativeQuery = true)
  Integer lockMember(UUID memberId);

  @Query(
      """
      select l.id from Loan l
      where l.status = PENDING and l.updatedAt < :untouchedSince
      order by l.createdAt limit 100
      """)
  List<UUID> findStalePendingIds(Instant untouchedSince);

  /** Returns 1 for the one caller that may finish the loan, 0 for everybody else. */
  @Modifying
  @Query(
      """
      update Loan l set l.updatedAt = :now, l.version = l.version + 1
      where l.id = :id and l.status = PENDING and l.updatedAt < :untouchedSince
      """)
  int claimPending(UUID id, Instant untouchedSince, Instant now);

  @Query(
      value =
          """
          select * from loans
          where status = 'BORROWED'
            and due_on between :today and :lastDay
            and due_soon_notified_on is distinct from due_on
          order by due_on limit 100
          for update skip locked
          """,
      nativeQuery = true)
  List<Loan> lockDueSoonWithoutNotice(LocalDate today, LocalDate lastDay);

  @Query(
      value =
          """
          select * from loans
          where status = 'BORROWED'
            and due_on < :today
            and overdue_notified_on is distinct from due_on
          order by due_on limit 100
          for update skip locked
          """,
      nativeQuery = true)
  List<Loan> lockOverdueWithoutNotice(LocalDate today);
}
