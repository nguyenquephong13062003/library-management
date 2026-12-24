package com.library.circulation.feature.loan.repository;

import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.entity.LoanStatus;
import java.time.LocalDate;
import java.util.Collection;
import java.util.UUID;
import org.springframework.data.jpa.domain.Specification;

/** Optional list filters; each one is added only when the caller uses it. */
public final class LoanSpecifications {

  private static final String STATUS = "status";
  private static final String DUE_ON = "dueOn";

  private LoanSpecifications() {}

  public static Specification<Loan> ownedBy(UUID userId) {
    return (root, query, builder) -> builder.equal(root.get("memberUserId"), userId);
  }

  public static Specification<Loan> ofMember(UUID memberId) {
    return (root, query, builder) -> builder.equal(root.get("memberId"), memberId);
  }

  public static Specification<Loan> hasStatus(Collection<LoanStatus> statuses) {
    return (root, query, builder) -> root.get(STATUS).in(statuses);
  }

  public static Specification<Loan> isOverdue(LocalDate today) {
    return (root, query, builder) ->
        builder.and(
            builder.equal(root.get(STATUS), LoanStatus.BORROWED),
            builder.lessThan(root.get(DUE_ON), today));
  }

  /** Includes loans without a due date, which a plain NOT would lose. */
  public static Specification<Loan> isNotOverdue(LocalDate today) {
    return (root, query, builder) ->
        builder.or(
            builder.notEqual(root.get(STATUS), LoanStatus.BORROWED),
            builder.greaterThanOrEqualTo(root.get(DUE_ON), today));
  }

  public static Specification<Loan> dueFrom(LocalDate from) {
    return (root, query, builder) -> builder.greaterThanOrEqualTo(root.get(DUE_ON), from);
  }

  public static Specification<Loan> dueBefore(LocalDate to) {
    return (root, query, builder) -> builder.lessThan(root.get(DUE_ON), to);
  }
}
