package com.library.circulation.feature.outbox.entity;

import com.library.circulation.common.persistence.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "outbox_events")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OutboxEvent extends BaseEntity {

  @Column(nullable = false, updatable = false, length = 200)
  private String topic;

  @Column(nullable = false, updatable = false, length = 100)
  private String messageKey;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(nullable = false, updatable = false)
  private String payload;

  private Instant publishedAt;

  public static OutboxEvent create(String topic, String messageKey, String payload) {
    OutboxEvent event = new OutboxEvent();
    event.topic = topic;
    event.messageKey = messageKey;
    event.payload = payload;
    return event;
  }

  public void markPublished(Instant now) {
    publishedAt = now;
  }
}
