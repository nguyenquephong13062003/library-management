package com.library.notification.feature.notification.service;

import com.library.notification.common.exception.BusinessException;
import com.library.notification.common.persistence.PageQuery;
import com.library.notification.common.persistence.ProcessedMessages;
import com.library.notification.common.security.AnyUser;
import com.library.notification.common.security.CurrentUser;
import com.library.notification.feature.notification.dto.NotificationResponse;
import com.library.notification.feature.notification.entity.Notification;
import com.library.notification.feature.notification.exception.NotificationErrorCode;
import com.library.notification.feature.notification.mapper.NotificationMapper;
import com.library.notification.feature.notification.repository.NotificationRepository;
import java.time.Clock;
import java.time.format.DateTimeFormatter;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Everybody, staff included, sees only the notifications addressed to them. */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationService {

  private static final Set<String> SORTABLE = Set.of("createdAt", "dueOn");
  private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");

  private final NotificationRepository notificationRepository;
  private final NotificationMapper notificationMapper;
  private final ProcessedMessages processedMessages;
  private final MessageSource messageSource;
  private final CurrentUser currentUser;
  private final Clock clock;

  @AnyUser
  public Page<NotificationResponse> listMine(Boolean unread, PageQuery page) {
    UUID userId = currentUser.id();
    Pageable pageable = page.toPageable(SORTABLE, Sort.by("createdAt").descending());
    Page<Notification> notifications;
    if (unread == null) {
      notifications = notificationRepository.findByUserId(userId, pageable);
    } else if (unread) {
      notifications = notificationRepository.findByUserIdAndReadAtIsNull(userId, pageable);
    } else {
      notifications = notificationRepository.findByUserIdAndReadAtIsNotNull(userId, pageable);
    }
    return notifications.map(this::toResponse);
  }

  @AnyUser
  @Transactional
  public NotificationResponse markRead(UUID id) {
    Notification notification =
        notificationRepository
            .findByIdAndUserId(id, currentUser.id())
            .orElseThrow(() -> new BusinessException(NotificationErrorCode.NOTIFICATION_NOT_FOUND));
    notification.markRead(clock.instant());
    return toResponse(notification);
  }

  /** Called only by the message consumer, so there is no user whose role could be checked. */
  @Transactional
  public void deliver(UUID messageId, Notification notification) {
    if (!processedMessages.markIfNew(messageId)) {
      log.info("Message {} was already handled", messageId);
      return;
    }
    notificationRepository.save(notification);
    log.info("Notice {} created for loan {}", notification.getType(), notification.getLoanId());
  }

  private NotificationResponse toResponse(Notification notification) {
    String message =
        messageSource.getMessage(
            "notification." + notification.getType(),
            new Object[] {notification.getBookTitle(), DATE.format(notification.getDueOn())},
            LocaleContextHolder.getLocale());
    return notificationMapper.toResponse(notification, message);
  }
}
