package com.library.member.feature.member.entity;

import com.library.member.common.exception.BusinessException;
import com.library.member.common.persistence.BaseEntity;
import com.library.member.feature.member.exception.MemberErrorCode;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "members")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Member extends BaseEntity {

  // Loans and fines copy this ID to decide who owns them, so it must never change.
  @Column(nullable = false, updatable = false)
  private UUID userId;

  @Column(nullable = false, updatable = false, length = 20)
  private String cardNumber;

  @Column(nullable = false, length = 200)
  private String fullName;

  @Column(nullable = false, length = 254)
  private String email;

  @Column(length = 20)
  private String phone;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, length = 20)
  private CardStatus cardStatus;

  @Column(nullable = false)
  private LocalDate cardExpiresOn;

  public static Member create(
      UUID userId,
      String cardNumber,
      String fullName,
      String email,
      String phone,
      LocalDate cardExpiresOn) {
    Member member = new Member();
    member.userId = userId;
    member.cardNumber = cardNumber;
    member.cardStatus = CardStatus.ACTIVE;
    member.setDetails(fullName, email, phone, cardExpiresOn);
    return member;
  }

  public void update(String newFullName, String newEmail, String newPhone, LocalDate newExpiry) {
    if (cardStatus == CardStatus.CLOSED) {
      throw new BusinessException(MemberErrorCode.MEMBER_CARD_CLOSED);
    }
    setDetails(newFullName, newEmail, newPhone, newExpiry);
  }

  public void suspendCard() {
    requireStatus(cardStatus == CardStatus.ACTIVE);
    cardStatus = CardStatus.SUSPENDED;
  }

  public void reactivateCard() {
    requireStatus(cardStatus == CardStatus.SUSPENDED);
    cardStatus = CardStatus.ACTIVE;
  }

  public void closeCard() {
    requireStatus(cardStatus != CardStatus.CLOSED);
    cardStatus = CardStatus.CLOSED;
  }

  private void setDetails(String name, String mail, String telephone, LocalDate expiry) {
    this.fullName = name;
    this.email = mail;
    this.phone = telephone;
    this.cardExpiresOn = expiry;
  }

  private static void requireStatus(boolean allowed) {
    if (!allowed) {
      throw new BusinessException(MemberErrorCode.MEMBER_CARD_STATUS_CONFLICT);
    }
  }
}
