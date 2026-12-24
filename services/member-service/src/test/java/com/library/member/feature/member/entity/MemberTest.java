package com.library.member.feature.member.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.library.member.common.exception.BusinessException;
import com.library.member.feature.member.exception.MemberErrorCode;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class MemberTest {

  private static final LocalDate EXPIRY = LocalDate.of(2030, 1, 1);

  private final Member member =
      Member.create(UUID.randomUUID(), "TV-1", "Độc giả", "a@example.com", null, EXPIRY);

  @Test
  void closeCard_suspendedCard_isAllowed() {
    member.suspendCard();

    member.closeCard();

    assertThat(member.getCardStatus()).isEqualTo(CardStatus.CLOSED);
  }

  @Test
  void update_closedCard_isRejected() {
    member.closeCard();

    assertThatThrownBy(() -> member.update("Tên mới", "b@example.com", null, EXPIRY))
        .isInstanceOfSatisfying(
            BusinessException.class,
            ex -> assertThat(ex.getErrorCode()).isEqualTo(MemberErrorCode.MEMBER_CARD_CLOSED));
  }
}
