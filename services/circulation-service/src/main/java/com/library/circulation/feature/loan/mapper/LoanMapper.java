package com.library.circulation.feature.loan.mapper;

import com.library.circulation.feature.loan.dto.LoanRenewalResponse;
import com.library.circulation.feature.loan.dto.LoanResponse;
import com.library.circulation.feature.loan.dto.LoanSummaryResponse;
import com.library.circulation.feature.loan.entity.Loan;
import com.library.circulation.feature.loan.entity.LoanRenewal;
import java.time.LocalDate;
import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface LoanMapper {

  @Mapping(target = "isOverdue", expression = "java(loan.isOverdue(today))")
  LoanResponse toResponse(Loan loan, @Context LocalDate today);

  @Mapping(target = "isOverdue", expression = "java(loan.isOverdue(today))")
  LoanSummaryResponse toSummary(Loan loan, @Context LocalDate today);

  @Mapping(target = "renewedAt", source = "createdAt")
  LoanRenewalResponse toResponse(LoanRenewal renewal);
}
