package com.live2ver.web.common.event;

public interface DomainEventPublisher {
    void publish(OutboxEvent event);
}
