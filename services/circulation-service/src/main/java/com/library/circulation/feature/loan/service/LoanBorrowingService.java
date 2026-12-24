package com.library.circulation.feature.loan.service;

import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.common.exception.BusinessException;
import com.library.circulation.common.security.CurrentUser;
import com.library.circulation.common.security.StaffOnly;
import com.library.circulation.feature.loan.client.CatalogApi;
import com.library.circulation.feature.loan.client.InventoryApi;
import com.library.circulation.feature.loan.client.LibraryServicesClient;
import com.library.circulation.feature.loan.client.MemberApi;
import com.library.circulation.feature.loan.dto.CreateLoanRequest;
import com.library.circulation.feature.loan.dto.LoanResponse;
import com.library.circulation.feature.loan.entity.IdempotencyKey;
import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.entity.LoanStatus;
import com.library.circulation.feature.loan.exception.LoanErrorCode;
import com.library.circulation.feature.loan.mapper.LoanMapper;
import com.library.circulation.feature.loan.repository.IdempotencyKeyRepository;
import com.library.circulation.feature.loan.repository.LoanRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.web.client.HttpClientErrorException;

/**
 * Lends a copy in three steps: store a PENDING loan, ask inventory-service for a copy, then confirm
 * or reject the loan. Database work runs in short transactions around the HTTP calls, never across
 * them. If the answer of inventory-service is lost, {@link #reconcilePending} finishes the loan.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LoanBorrowingService {

  private static final Set<LoanStatus> ACTIVE = EnumSet.of(LoanStatus.PENDING, LoanStatus.BORROWED);

  private final LoanRepository loanRepository;
  private final IdempotencyKeyRepository idempotencyKeyRepository;
  private final LibraryServicesClient services;
  private final LoanMapper loanMapper;
  private final LoanProperties properties;
  private final CurrentUser currentUser;
  private final LibraryCalendar calendar;
  private final TransactionTemplate transaction;

  /** The result is still PENDING when inventory-service could not be reached. */
  @StaffOnly
  public LoanResponse borrow(CreateLoanRequest request, String idempotencyKey) {
    UUID userId = currentUser.id();
    String requestHash = hash(request);
    Optional<Loan> earlier = findEarlier(userId, idempotencyKey, requestHash);
    if (earlier.isPresent()) {
      return toResult(earlier.get());
    }
    MemberApi.Member member =
        services
            .findMember(request.memberId())
            .orElseThrow(() -> new BusinessException(LoanErrorCode.LOAN_MEMBER_NOT_FOUND));
    if (!member.canBorrow(calendar.today())) {
      throw new BusinessException(LoanErrorCode.MEMBER_CARD_NOT_USABLE);
    }
    CatalogApi.Book book =
        services
            .findBook(request.bookId())
            .filter(CatalogApi.Book::isActive)
            .orElseThrow(() -> new BusinessException(LoanErrorCode.LOAN_BOOK_NOT_AVAILABLE));
    Loan loan;
    try {
      loan = transaction.execute(status -> open(member, book, userId, idempotencyKey, requestHash));
    } catch (DataIntegrityViolationException | BusinessException ex) {
      // The same key may have arrived twice at once; then the other request owns the loan.
      return findEarlier(userId, idempotencyKey, requestHash)
          .map(this::toResult)
          .orElseThrow(() -> ex);
    }
    return toResult(complete(loan));
  }

  /** Called by the scheduler. Returns how many loans left the PENDING state. */
  public int reconcilePending() {
    Instant cutoff = calendar.now().minus(properties.pendingTimeout());
    int completed = 0;
    for (UUID id : loanRepository.findStalePendingIds(cutoff)) {
      if (claim(id, cutoff) && !complete(loanRepository.findById(id).orElseThrow()).isPending()) {
        completed++;
      }
    }
    return completed;
  }

  /**
   * Makes sure only one thread or instance finishes a loan. A claim lasts for the pending timeout,
   * which is longer than all retries of one call together.
   */
  private boolean claim(UUID id, Instant cutoff) {
    return transaction.execute(
        status -> loanRepository.claimPending(id, cutoff, calendar.now()) == 1);
  }

  private Optional<Loan> findEarlier(UUID userId, String key, String requestHash) {
    return idempotencyKeyRepository
        .findByUserIdAndKey(userId, key)
        .map(earlier -> {
          if (!earlier.getRequestHash().equals(requestHash)) {
            throw new BusinessException(LoanErrorCode.IDEMPOTENCY_KEY_REUSED);
          }
          return loanRepository.findById(earlier.getLoanId()).orElseThrow();
        });
  }

  private Loan open(
      MemberApi.Member member,
      CatalogApi.Book book,
      UUID userId,
      String idempotencyKey,
      String requestHash) {
    loanRepository.lockMember(member.id());
    if (loanRepository.countByMemberIdAndStatusIn(member.id(), ACTIVE)
        >= properties.maxActiveLoans()) {
      throw new BusinessException(LoanErrorCode.LOAN_LIMIT_EXCEEDED);
    }
    Loan loan =
        loanRepository.save(Loan.open(member.id(), member.userId(), book.id(), book.title()));
    idempotencyKeyRepository.save(
        IdempotencyKey.create(userId, idempotencyKey, requestHash, loan.getId()));
    return loan;
  }

  private Loan complete(Loan pending) {
    Optional<InventoryApi.Reservation> reservation;
    try {
      reservation = services.reserveCopy(pending.getId(), pending.getBookId());
    } catch (BusinessException | HttpClientErrorException ex) {
      log.warn("Loan {} stays pending: {}", pending.getId(), ex.getMessage());
      return pending;
    }
    return transaction.execute(status -> settle(pending.getId(), reservation));
  }

  private Loan settle(UUID loanId, Optional<InventoryApi.Reservation> reservation) {
    Loan loan = loanRepository.findById(loanId).orElseThrow();
    if (!loan.isPending()) {
      log.error("Loan {} was already {} when its copy arrived", loan.getId(), loan.getStatus());
      return loan;
    }
    if (reservation.isPresent()) {
      loan.confirm(
          reservation.get().bookCopyId(),
          reservation.get().barcode(),
          calendar.now(),
          calendar.today().plusDays(properties.loanDays()));
    } else {
      loan.reject(LoanErrorCode.NO_COPY_AVAILABLE);
    }
    log.info("Loan {} is now {}", loan.getId(), loan.getStatus());
    return loanRepository.saveAndFlush(loan);
  }

  private LoanResponse toResult(Loan loan) {
    if (loan.getStatus() == LoanStatus.REJECTED) {
      throw new BusinessException(LoanErrorCode.valueOf(loan.getRejectionReason()));
    }
    return loanMapper.toResponse(loan, calendar.today());
  }

  private static String hash(CreateLoanRequest request) {
    String content = request.memberId() + "|" + request.bookId();
    try {
      return HexFormat.of()
          .formatHex(
              MessageDigest.getInstance("SHA-256")
                  .digest(content.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("Every Java runtime provides SHA-256", ex);
    }
  }
}
