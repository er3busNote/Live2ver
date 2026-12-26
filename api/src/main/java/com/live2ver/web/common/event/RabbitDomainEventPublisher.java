package com.live2ver.web.common.event;

import java.util.Locale;
import java.util.Map;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "app.rabbitmq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RabbitDomainEventPublisher implements DomainEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final String exchange;

    public RabbitDomainEventPublisher(
        RabbitTemplate rabbitTemplate,
        @Value("${app.rabbitmq.exchange:live2ver.events}") String exchange
    ) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
    }

    @Override
    public void publish(OutboxEvent event) {
        String routingKey = event.getAggregateType().toLowerCase(Locale.ROOT)
            + "." + event.getEventType().toLowerCase(Locale.ROOT);
        Map<String, Object> envelope = Map.of(
            "eventId", event.getEventUuid(),
            "eventType", event.getEventType(),
            "aggregateType", event.getAggregateType(),
            "aggregateId", event.getAggregateId(),
            "timestamp", event.getCreatedAt().toString(),
            "payload", event.getEventPayload()
        );
        rabbitTemplate.convertAndSend(exchange, routingKey, envelope);
    }
}
