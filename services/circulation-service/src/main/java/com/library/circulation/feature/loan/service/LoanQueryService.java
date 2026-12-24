package com.library.circulation.feature.loan.service;

import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.common.exception.BusinessException;
import com.library.circulation.common.persistence.PageQuery;
import com.library.circulation.common.security.AnyUser;
import com.library.circulation.common.security.CurrentUser;
import com.library.circulation.common.security.Role;
import com.library.circulation.feature.loan.dto.LoanRenewalResponse;
import com.library.circulation.feature.loan.dto.LoanResponse;
import com.library.circulation.feature.loan.dto.LoanSearchRequest;
import com.library.circulation.feature.loan.dto.LoanSummaryResponse;
import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.exception.LoanErrorCode;
import com.library.circulation.feature.loan.mapper.LoanMapper;
import com.library.circulation.feature.loan.repository.LoanRenewalRepository;
import com.library.circulation.feature.loan.repository.LoanRepository;
import com.library.circulation.feature.loan.repository.LoanSpecifications;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads loans. Staff see every loan, readers only their own. */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanQueryService {

  private static final Set<String> SORTABLE = Set.of("dueOn", "createdAt", "status");
  private static final Set<String> SORTABLE_RENEWALS = Set.of("renewalNumber");

  private final LoanRepository loanRepository;
  private final LoanRenewalRepository loanRenewalRepository;
  private final LoanMapper loanMapper;
  private final CurrentUser currentUser;
  private final LibraryCalendar calendar;

  @AnyUser
  public Page<LoanSummaryResponse> search(LoanSearchRequest request, PageQuery page) {
    LocalDate today = calendar.today();
    return loanRepository
        .findAll(
            Specification.allOf(filters(request, today)),
            page.toPageable(SORTABLE, Sort.by("createdAt").descending()))
        .map(loan -> loanMapper.toSummary(loan, today));
  }

  @AnyUser
  public LoanResponse getById(UUID id) {
    return loanMapper.toResponse(findVisible(id), calendar.today());
  }

  @AnyUser
  public Page<LoanRenewalResponse> listRenewals(UUID loanId, PageQuery page) {
    Loan loan = findVisible(loanId);
    return loanRenewalRepository
        .findByLoanId(loan.getId(), page.toPageable(SORTABLE_RENEWALS, Sort.by("renewalNumber")))
        .map(loanMapper::toResponse);
  }

  /** A loan of somebody else looks as if it did not exist. */
  Loan findVisible(UUID id) {
    Optional<Loan> loan =
        seesAllLoans()
            ? loanRepository.findById(id)
            : loanRepository.findByIdAndMemberUserId(id, currentUser.id());
    return loan.orElseThrow(() -> new BusinessException(LoanErrorCode.LOAN_NOT_FOUND));
  }

  private boolean seesAllLoans() {
    return currentUser.hasAnyRole(Role.ADMIN, Role.LIBRARIAN);
  }

  private List<Specification<Loan>> filters(LoanSearchRequest request, LocalDate today) {
    List<Specification<Loan>> filters = new ArrayList<>();
    if (!seesAllLoans()) {
      filters.add(LoanSpecifications.ownedBy(currentUser.id()));
    }
    if (request.memberId() != null) {
      filters.add(LoanSpecifications.ofMember(request.memberId()));
    }
    if (request.status() != null && !request.status().isEmpty()) {
      filters.add(LoanSpecifications.hasStatus(request.status()));
    }
    if (request.overdue() != null) {
      filters.add(
          request.overdue()
              ? LoanSpecifications.isOverdue(today)
              : LoanSpecifications.isNotOverdue(today));
    }
    if (request.dueFrom() != null) {
      filters.add(LoanSpecifications.dueFrom(request.dueFrom()));
    }
    if (request.dueTo() != null) {
      filters.add(LoanSpecifications.dueBefore(request.dueTo()));
    }
    return filters;
  }
}
