package com.live2ver.web.common.event;

import com.live2ver.web.common.config.OutboxProperties;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@ConditionalOnProperty(prefix = "app.outbox", name = "enabled", havingValue = "true", matchIfMissing = true)
public class OutboxPublisher {
    private static final Logger log = LoggerFactory.getLogger(OutboxPublisher.class);
    private final OutboxEventRepository repository;
    private final DomainEventPublisher publisher;
    private final OutboxProperties properties;

    public OutboxPublisher(OutboxEventRepository repository, DomainEventPublisher publisher, OutboxProperties properties) {
        this.repository = repository;
        this.publisher = publisher;
        this.properties = properties;
    }

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:1000}")
    @Transactional
    public void publishPendingEvents() {
        List<OutboxEvent> pending = repository.findByPublishStatusOrderByEventIdAsc(
            OutboxEventStatus.PENDING, PageRequest.of(0, properties.getBatchSize())
        );
        for (OutboxEvent event : pending) {
            try {
                publisher.publish(event);
                event.markPublished();
            } catch (RuntimeException ex) {
                log.warn("Failed to publish outbox event {} (retry {})", event.getEventUuid(), event.getRetryCount() + 1, ex);
                event.recordFailure(ex.getMessage(), properties.getMaxRetry());
            }
        }
    }
}
