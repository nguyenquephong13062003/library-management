package com.library.fine.feature.fine.service;

import com.library.fine.common.exception.BusinessException;
import com.library.fine.common.persistence.PageQuery;
import com.library.fine.common.persistence.ProcessedMessages;
import com.library.fine.common.security.AnyUser;
import com.library.fine.common.security.CurrentUser;
import com.library.fine.common.security.Role;
import com.library.fine.feature.fine.dto.FineResponse;
import com.library.fine.feature.fine.entity.Fine;
import com.library.fine.feature.fine.entity.FinePolicy;
import com.library.fine.feature.fine.entity.ReturnedLoan;
import com.library.fine.feature.fine.exception.FineErrorCode;
import com.library.fine.feature.fine.mapper.FineMapper;
import com.library.fine.feature.fine.repository.FinePolicyRepository;
import com.library.fine.feature.fine.repository.FineRepository;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Staff see every fine, readers only their own. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class FineService {

  private static final Set<String> SORTABLE = Set.of("createdAt", "amount", "returnedOn");

  private final FineRepository fineRepository;
  private final FinePolicyRepository finePolicyRepository;
  private final ProcessedMessages processedMessages;
  private final FineMapper fineMapper;
  private final CurrentUser currentUser;

  @AnyUser
  public Page<FineResponse> search(UUID memberId, UUID loanId, PageQuery page) {
    List<Specification<Fine>> filters = new ArrayList<>();
    if (!seesAllFines()) {
      filters.add(FineRepository.ownedBy(currentUser.id()));
    }
    if (memberId != null) {
      filters.add(FineRepository.ofMember(memberId));
    }
    if (loanId != null) {
      filters.add(FineRepository.ofLoan(loanId));
    }
    return fineRepository
        .findAll(
            Specification.allOf(filters),
            page.toPageable(SORTABLE, Sort.by("createdAt").descending()))
        .map(fineMapper::toResponse);
  }

  @AnyUser
  public FineResponse getById(UUID id) {
    Optional<Fine> fine =
        seesAllFines()
            ? fineRepository.findById(id)
            : fineRepository.findByIdAndMemberUserId(id, currentUser.id());
    return fine.map(fineMapper::toResponse)
        .orElseThrow(() -> new BusinessException(FineErrorCode.FINE_NOT_FOUND));
  }

  /** Called only by the message consumer, so there is no user whose role could be checked. */
  @Transactional
  public void chargeIfLate(UUID messageId, ReturnedLoan loan) {
    if (!processedMessages.markIfNew(messageId)) {
      log.info("Message {} was already handled", messageId);
      return;
    }
    if (!loan.isLate()) {
      return;
    }
    FinePolicy policy =
        finePolicyRepository
            .findInForceOn(loan.returnedOn())
            .orElseThrow(
                () -> new IllegalStateException("No fine policy for " + loan.returnedOn()));
    Fine fine = fineRepository.save(Fine.calculate(loan, policy));
    log.info("Loan {} returned {} days late", fine.getLoanId(), fine.getDaysLate());
  }

  private boolean seesAllFines() {
    return currentUser.hasAnyRole(Role.ADMIN, Role.LIBRARIAN);
  }
}
