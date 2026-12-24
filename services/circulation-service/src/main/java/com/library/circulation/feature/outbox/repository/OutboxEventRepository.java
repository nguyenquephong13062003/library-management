package com.library.circulation.feature.outbox.repository;

import com.library.circulation.feature.outbox.entity.OutboxEvent;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, UUID> {

  /** IDs are UUIDv7, so ordering by ID is ordering by creation time. */
  List<OutboxEvent> findTop100ByPublishedAtIsNullOrderById();

  long countByPublishedAtIsNull();
}
