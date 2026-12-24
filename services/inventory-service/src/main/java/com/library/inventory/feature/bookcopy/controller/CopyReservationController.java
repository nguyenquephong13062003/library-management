package com.library.inventory.feature.bookcopy.controller;

import com.library.inventory.common.response.ApiResponse;
import com.library.inventory.feature.bookcopy.dto.CopyReservationResponse;
import com.library.inventory.feature.bookcopy.dto.CreateCopyReservationRequest;
import com.library.inventory.feature.bookcopy.service.CopyReservationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Internal endpoint for circulation-service; the gateway does not route it. */
@RestController
@RequestMapping("/api/v1/copy-reservations")
@RequiredArgsConstructor
public class CopyReservationController {

  private final CopyReservationService copyReservationService;

  @PostMapping
  public ApiResponse<CopyReservationResponse> reserve(
      @Valid @RequestBody CreateCopyReservationRequest request) {
    return ApiResponse.of(copyReservationService.reserve(request));
  }
}
