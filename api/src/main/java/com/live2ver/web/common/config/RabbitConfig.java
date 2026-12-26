package com.live2ver.web.common.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(prefix = "app.rabbitmq", name = "enabled", havingValue = "true", matchIfMissing = true)
public class RabbitConfig {
    public static final String QUEUE_REALTIME_GATEWAY = "live2ver.realtime.gateway";
    public static final String QUEUE_NOTIFICATION = "live2ver.worker.notification";
    public static final String QUEUE_ANALYTICS = "live2ver.worker.analytics";

    @Bean
    public TopicExchange eventsExchange(@Value("${app.rabbitmq.exchange:live2ver.events}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue realtimeGatewayQueue() {
        return new Queue(QUEUE_REALTIME_GATEWAY, true);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(QUEUE_NOTIFICATION, true);
    }

    @Bean
    public Queue analyticsQueue() {
        return new Queue(QUEUE_ANALYTICS, true);
    }

    @Bean
    public Binding realtimeLiveBinding(Queue realtimeGatewayQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(realtimeGatewayQueue).to(eventsExchange).with("live.*");
    }

    @Bean
    public Binding realtimeChatBinding(Queue realtimeGatewayQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(realtimeGatewayQueue).to(eventsExchange).with("chat.*");
    }

    @Bean
    public Binding realtimeGiftBinding(Queue realtimeGatewayQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(realtimeGatewayQueue).to(eventsExchange).with("gift.*");
    }

    @Bean
    public Binding notificationBinding(Queue notificationQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(notificationQueue).to(eventsExchange).with("#");
    }

    @Bean
    public Binding analyticsBinding(Queue analyticsQueue, TopicExchange eventsExchange) {
        return BindingBuilder.bind(analyticsQueue).to(eventsExchange).with("#");
    }
}
