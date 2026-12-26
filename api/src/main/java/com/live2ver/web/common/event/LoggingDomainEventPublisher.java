package com.live2ver.web.common.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.rabbitmq", name = "enabled", havingValue = "false")
public class LoggingDomainEventPublisher implements DomainEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(LoggingDomainEventPublisher.class);

    @Override
    public void publish(OutboxEvent event) {
        log.debug("[OUTBOX-LOG] uuid={} aggregate={}/{} type={}",
            event.getEventUuid(), event.getAggregateType(), event.getAggregateId(), event.getEventType());
    }
}
