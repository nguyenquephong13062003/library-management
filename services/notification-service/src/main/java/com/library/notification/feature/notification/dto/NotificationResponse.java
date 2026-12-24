package com.library.notification.feature.notification.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record NotificationResponse(
    UUID id,
    String type,
    String message,
    UUID loanId,
    LocalDate dueOn,
    Instant readAt,
    Instant createdAt) {}
