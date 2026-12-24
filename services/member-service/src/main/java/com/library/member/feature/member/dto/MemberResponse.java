package com.library.member.feature.member.dto;

import java.time.LocalDate;
import java.util.UUID;

public record MemberResponse(
    UUID id,
    UUID userId,
    String cardNumber,
    String fullName,
    String email,
    String phone,
    String cardStatus,
    LocalDate cardExpiresOn,
    long version) {}
