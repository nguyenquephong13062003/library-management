package com.library.notification.common.persistence;

import java.sql.Timestamp;
import java.time.Clock;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/** Remembers handled messages, because Kafka may deliver the same message more than once. */
@Component
@RequiredArgsConstructor
public class ProcessedMessages {

  private final JdbcClient jdbcClient;
  private final Clock clock;

  /** Returns false when the message was handled before. Commits or rolls back with the caller. */
  @Transactional(propagation = Propagation.MANDATORY)
  public boolean markIfNew(UUID messageId) {
    return jdbcClient
            .sql(
                """
                insert into processed_messages (message_id, processed_at)
                values (:messageId, :processedAt)
                on conflict (message_id) do nothing
                """)
            .param("messageId", messageId)
            .param("processedAt", Timestamp.from(clock.instant()))
            .update()
        == 1;
  }
}
