package com.library.member.feature.member.dto;

import java.time.LocalDate;
import java.util.UUID;

public record MemberSummaryResponse(
    UUID id, String cardNumber, String fullName, String cardStatus, LocalDate cardExpiresOn) {}
