package com.library.member.feature.member.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.util.UUID;

public record CreateMemberRequest(
    @NotNull UUID userId,
    @NotBlank @Size(max = 20) String cardNumber,
    @NotBlank @Size(max = 200) String fullName,
    @NotBlank @Email @Size(max = 254) String email,
    @Size(max = 20) String phone,
    @NotNull LocalDate cardExpiresOn) {}
