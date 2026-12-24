package com.library.notification.feature.notification.entity;

import com.library.notification.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** An in-app notice for one reader about one due date. */
@Entity
@Table(name = "notifications")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Notification extends BaseEntity {

  @Column(nullable = false, updatable = false)
  private UUID memberId;

  @Column(nullable = false, updatable = false)
  private UUID userId;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false, updatable = false, length = 20)
  private NotificationType type;

  @Column(nullable = false, updatable = false)
  private UUID loanId;

  @Column(nullable = false, updatable = false, length = 300)
  private String bookTitle;

  @Column(nullable = false, updatable = false)
  private LocalDate dueOn;

  private Instant readAt;

  public static Notification create(
      NotificationType type,
      UUID memberId,
      UUID userId,
      UUID loanId,
      String bookTitle,
      LocalDate dueOn) {
    Notification notification = new Notification();
    notification.type = type;
    notification.memberId = memberId;
    notification.userId = userId;
    notification.loanId = loanId;
    notification.bookTitle = bookTitle;
    notification.dueOn = dueOn;
    return notification;
  }

  /** Keeps the first reading time when called again. */
  public void markRead(Instant now) {
    if (readAt == null) {
      readAt = now;
    }
  }
}
