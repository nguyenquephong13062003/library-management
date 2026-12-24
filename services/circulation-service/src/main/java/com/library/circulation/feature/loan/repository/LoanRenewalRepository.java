package com.library.circulation.feature.loan.repository;

import com.library.circulation.feature.loan.entity.LoanRenewal;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRenewalRepository extends JpaRepository<LoanRenewal, UUID> {

  Page<LoanRenewal> findByLoanId(UUID loanId, Pageable pageable);
}
