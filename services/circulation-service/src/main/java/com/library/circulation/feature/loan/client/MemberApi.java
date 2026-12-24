package com.library.circulation.feature.loan.client;

import com.library.circulation.common.response.ApiResponse;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.service.annotation.GetExchange;

/** The part of the member-service contract used here. */
public interface MemberApi {

  @GetExchange("/api/v1/members/{id}")
  ApiResponse<Member> getMember(@PathVariable UUID id);

  record Member(UUID id, UUID userId, String cardStatus, LocalDate cardExpiresOn) {

    public boolean canBorrow(LocalDate today) {
      return "ACTIVE".equals(cardStatus) && !cardExpiresOn.isBefore(today);
    }
  }
}
