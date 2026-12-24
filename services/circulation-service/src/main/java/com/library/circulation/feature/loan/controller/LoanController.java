package com.library.circulation.feature.loan.controller;

import com.library.circulation.common.persistence.PageQuery;
import com.library.circulation.common.response.ApiResponse;
import com.library.circulation.feature.loan.dto.CreateLoanRequest;
import com.library.circulation.feature.loan.dto.LoanRenewalResponse;
import com.library.circulation.feature.loan.dto.LoanResponse;
import com.library.circulation.feature.loan.dto.LoanSearchRequest;
import com.library.circulation.feature.loan.dto.LoanSummaryResponse;
import com.library.circulation.feature.loan.service.LoanBorrowingService;
import com.library.circulation.feature.loan.service.LoanQueryService;
import com.library.circulation.feature.loan.service.LoanRenewalService;
import com.library.circulation.feature.loan.service.LoanReturnService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/loans")
@RequiredArgsConstructor
public class LoanController {

  private final LoanQueryService loanQueryService;
  private final LoanBorrowingService loanBorrowingService;
  private final LoanReturnService loanReturnService;
  private final LoanRenewalService loanRenewalService;

  /** 201 when a copy is lent; 202 when the loan waits for inventory-service to come back. */
  @PostMapping
  public ResponseEntity<ApiResponse<LoanResponse>> create(
      @RequestHeader("Idempotency-Key") @NotBlank @Size(max = 100) String idempotencyKey,
      @Valid @RequestBody CreateLoanRequest request) {
    LoanResponse loan = loanBorrowingService.borrow(request, idempotencyKey);
    HttpStatus status = "PENDING".equals(loan.status()) ? HttpStatus.ACCEPTED : HttpStatus.CREATED;
    return ResponseEntity.status(status)
        .location(URI.create("/api/v1/loans/" + loan.id()))
        .body(ApiResponse.of(loan));
  }

  @GetMapping
  public ApiResponse<List<LoanSummaryResponse>> search(
      @Valid @ParameterObject LoanSearchRequest request, @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(loanQueryService.search(request, page));
  }

  @GetMapping("/{id}")
  public ApiResponse<LoanResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(loanQueryService.getById(id));
  }

  @PostMapping("/{id}/return")
  public ApiResponse<LoanResponse> returnLoan(@PathVariable UUID id) {
    return ApiResponse.of(loanReturnService.returnLoan(id));
  }

  @PostMapping("/{id}/renew")
  public ApiResponse<LoanResponse> renew(@PathVariable UUID id) {
    return ApiResponse.of(loanRenewalService.renew(id));
  }

  @GetMapping("/{id}/renewals")
  public ApiResponse<List<LoanRenewalResponse>> listRenewals(
      @PathVariable UUID id, @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(loanQueryService.listRenewals(id, page));
  }
}
