package com.live2ver.web.common.event;

import java.util.List;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {
    List<OutboxEvent> findByPublishStatusOrderByEventIdAsc(OutboxEventStatus status, Pageable pageable);
    long countByPublishStatus(OutboxEventStatus status);
}
