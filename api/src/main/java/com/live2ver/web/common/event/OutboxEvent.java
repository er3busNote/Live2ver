package com.live2ver.web.common.event;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "OUTBOX_EVENT")
public class OutboxEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EVENT_ID")
    private Long eventId;

    @Column(name = "EVENT_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String eventUuid;

    @Column(name = "AGGREGATE_TYPE", nullable = false, length = 50)
    private String aggregateType;

    @Column(name = "AGGREGATE_ID", nullable = false, length = 100)
    private String aggregateId;

    @Column(name = "EVENT_TYPE", nullable = false, length = 100)
    private String eventType;

    @Column(name = "EVENT_PAYLOAD", nullable = false, columnDefinition = "LONGTEXT")
    private String eventPayload;

    @Enumerated(EnumType.STRING)
    @Column(name = "PUBLISH_STATUS", nullable = false, length = 20)
    private OutboxEventStatus publishStatus = OutboxEventStatus.PENDING;

    @Column(name = "RETRY_COUNT", nullable = false)
    private int retryCount = 0;

    @Column(name = "LAST_ERROR", length = 1000)
    private String lastError;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @Column(name = "PUBLISHED_AT")
    private Instant publishedAt;

    protected OutboxEvent() {}

    public OutboxEvent(String aggregateType, String aggregateId, String eventType, String eventPayload) {
        this.eventUuid = UuidManager.generateUuid();
        this.aggregateType = aggregateType;
        this.aggregateId = aggregateId;
        this.eventType = eventType;
        this.eventPayload = eventPayload;
        this.publishStatus = OutboxEventStatus.PENDING;
        this.retryCount = 0;
        this.createdAt = Instant.now();
    }

    public void markPublished() {
        this.publishStatus = OutboxEventStatus.PUBLISHED;
        this.publishedAt = Instant.now();
        this.lastError = null;
    }

    public void recordFailure(String error, int maxRetry) {
        this.retryCount++;
        this.lastError = error != null && error.length() > 1000 ? error.substring(0, 1000) : error;
        if (this.retryCount >= maxRetry) {
            this.publishStatus = OutboxEventStatus.FAILED;
        }
    }

    public Long getEventId() { return eventId; }
    public String getEventUuid() { return eventUuid; }
    public String getAggregateType() { return aggregateType; }
    public String getAggregateId() { return aggregateId; }
    public String getEventType() { return eventType; }
    public String getEventPayload() { return eventPayload; }
    public OutboxEventStatus getPublishStatus() { return publishStatus; }
    public int getRetryCount() { return retryCount; }
    public String getLastError() { return lastError; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getPublishedAt() { return publishedAt; }
}
