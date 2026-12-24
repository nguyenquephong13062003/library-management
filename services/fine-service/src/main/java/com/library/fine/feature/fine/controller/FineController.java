package com.library.fine.feature.fine.controller;

import com.library.fine.common.persistence.PageQuery;
import com.library.fine.common.response.ApiResponse;
import com.library.fine.feature.fine.dto.FineResponse;
import com.library.fine.feature.fine.service.FineService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fines")
@RequiredArgsConstructor
public class FineController {

  private final FineService fineService;

  @GetMapping
  public ApiResponse<List<FineResponse>> search(
      @RequestParam(required = false) UUID memberId,
      @RequestParam(required = false) UUID loanId,
      @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(fineService.search(memberId, loanId, page));
  }

  @GetMapping("/{id}")
  public ApiResponse<FineResponse> getById(@PathVariable UUID id) {
    return ApiResponse.of(fineService.getById(id));
  }
}
