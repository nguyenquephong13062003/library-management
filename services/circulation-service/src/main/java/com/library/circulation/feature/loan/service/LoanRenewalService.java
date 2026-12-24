package com.library.circulation.feature.loan.service;

import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.common.exception.BusinessException;
import com.library.circulation.common.security.AnyUser;
import com.library.circulation.common.security.CurrentUser;
import com.library.circulation.feature.loan.client.LibraryServicesClient;
import com.library.circulation.feature.loan.dto.LoanResponse;
import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.exception.LoanErrorCode;
import com.library.circulation.feature.loan.mapper.LoanMapper;
import com.library.circulation.feature.loan.repository.LoanRenewalRepository;
import com.library.circulation.feature.loan.repository.LoanRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

@Service
@RequiredArgsConstructor
public class LoanRenewalService {

  private final LoanQueryService loanQueryService;
  private final LoanRepository loanRepository;
  private final LoanRenewalRepository loanRenewalRepository;
  private final LibraryServicesClient services;
  private final LoanMapper loanMapper;
  private final LoanProperties properties;
  private final CurrentUser currentUser;
  private final LibraryCalendar calendar;
  private final TransactionTemplate transaction;

  /** The card is checked over HTTP first; only the change itself runs in a transaction. */
  @AnyUser
  public LoanResponse renew(UUID id) {
    Loan visible = loanQueryService.findVisible(id);
    boolean cardUsable =
        services
            .findMember(visible.getMemberId())
            .filter(member -> member.canBorrow(calendar.today()))
            .isPresent();
    if (!cardUsable) {
      throw new BusinessException(LoanErrorCode.MEMBER_CARD_NOT_USABLE);
    }
    Loan renewed = transaction.execute(status -> extend(id));
    return loanMapper.toResponse(renewed, calendar.today());
  }

  private Loan extend(UUID id) {
    Loan loan = loanRepository.findById(id).orElseThrow();
    var renewal =
        loan.renew(
            calendar.today(), properties.maxRenewals(), properties.renewalDays(), currentUser.id());
    loanRepository.saveAndFlush(loan);
    loanRenewalRepository.save(renewal);
    return loan;
  }
}
