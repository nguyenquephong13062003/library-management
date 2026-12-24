package com.library.circulation.feature.loan.service;

import com.library.circulation.common.config.LibraryCalendar;
import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.messaging.LoanEventPublisher;
import com.library.circulation.feature.loan.repository.LoanRepository;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Announces loans that are nearly due or overdue, one batch per call. A loan is announced once per
 * due date, so repeating a run does no harm and a missed day is caught up by the next run.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class LoanReminderService {

  private final LoanRepository loanRepository;
  private final LoanEventPublisher loanEventPublisher;
  private final LoanProperties properties;
  private final LibraryCalendar calendar;

  @Transactional
  public int announceDueSoon() {
    LocalDate today = calendar.today();
    List<Loan> loans =
        loanRepository.lockDueSoonWithoutNotice(today, today.plusDays(properties.dueSoonDays()));
    loans.forEach(loan -> {
      loanEventPublisher.dueSoon(loan);
      loan.markDueSoonNotified();
    });
    return loans.size();
  }

  @Transactional
  public int announceOverdue() {
    List<Loan> loans = loanRepository.lockOverdueWithoutNotice(calendar.today());
    loans.forEach(loan -> {
      loanEventPublisher.overdue(loan);
      loan.markOverdueNotified();
    });
    return loans.size();
  }
}
