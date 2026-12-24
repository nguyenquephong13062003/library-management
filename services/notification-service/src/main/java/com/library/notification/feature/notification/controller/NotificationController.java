package com.library.notification.feature.notification.controller;

import com.library.notification.common.persistence.PageQuery;
import com.library.notification.common.response.ApiResponse;
import com.library.notification.feature.notification.dto.NotificationResponse;
import com.library.notification.feature.notification.service.NotificationService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {

  private final NotificationService notificationService;

  @GetMapping
  public ApiResponse<List<NotificationResponse>> listMine(
      @RequestParam(required = false) Boolean unread, @Valid @ParameterObject PageQuery page) {
    return ApiResponse.of(notificationService.listMine(unread, page));
  }

  @PostMapping("/{id}/read")
  public ApiResponse<NotificationResponse> markRead(@PathVariable UUID id) {
    return ApiResponse.of(notificationService.markRead(id));
  }
}
