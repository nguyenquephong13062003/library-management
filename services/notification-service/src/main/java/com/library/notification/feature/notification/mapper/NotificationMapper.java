package com.library.notification.feature.notification.mapper;

import com.library.notification.feature.notification.dto.NotificationResponse;
import com.library.notification.feature.notification.entity.Notification;
import org.mapstruct.Mapper;

@Mapper
public interface NotificationMapper {

  NotificationResponse toResponse(Notification notification, String message);
}
