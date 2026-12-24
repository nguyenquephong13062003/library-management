package com.library.fine.feature.fine.controller;

import com.library.fine.common.persistence.PageQuery;
import com.library.fine.common.response.ApiResponse;
import com.library.fine.feature.fine.dto.CreateFinePolicyRequest;
import com.library.fine.feature.fine.dto.FinePolicyResponse;
import com.library.fine.feature.fine.service.FinePolicyService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/fine-policies")
@RequiredArgsConstructor
public class FinePolicyController {

  private static final String PATH = "/api/v1/fine-policies";

  private final FinePolicyService finePolicyService;

  @GetMapping
  public ApiResponse<List<FinePolicyResponse>> list(@Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(finePolicyService.list(page));
  }

  /** The contract has no endpoint for a single policy, so Location points to the list. */
  @PostMapping
  public ResponseEntity<ApiResponse<FinePolicyResponse>> create(
      @Valid @RequestBody CreateFinePolicyRequest request) {
    return ResponseEntity.created(URI.create(PATH))
        .body(ApiResponse.of(finePolicyService.create(request)));
  }
}
