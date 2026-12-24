package com.library.circulation.feature.loan.service;

import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.common.exception.BusinessException;
import com.library.circulation.common.security.StaffOnly;
import com.library.circulation.feature.loan.dto.LoanResponse;
import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.exception.LoanErrorCode;
import com.library.circulation.feature.loan.mapper.LoanMapper;
import com.library.circulation.feature.loan.messaging.LoanEventPublisher;
import com.library.circulation.feature.loan.repository.LoanRepository;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanReturnService {

  private final LoanRepository loanRepository;
  private final LoanEventPublisher loanEventPublisher;
  private final LoanMapper loanMapper;
  private final LibraryCalendar calendar;

  /** The copy is freed and the fine is calculated by the services that receive the event. */
  @StaffOnly
  @Transactional
  public LoanResponse returnLoan(UUID id) {
    Loan loan =
        loanRepository
            .findById(id)
            .orElseThrow(() -> new BusinessException(LoanErrorCode.LOAN_NOT_FOUND));
    loan.markReturned(calendar.now());
    loanRepository.saveAndFlush(loan);
    loanEventPublisher.returned(loan);
    return loanMapper.toResponse(loan, calendar.today());
  }
}
