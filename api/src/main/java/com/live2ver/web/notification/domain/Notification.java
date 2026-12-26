package com.live2ver.web.notification.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "NOTIFICATION")
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "NOTIFICATION_ID")
    private Long notificationId;

    @Column(name = "NOTIFICATION_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String notificationUuid;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "NOTIFICATION_TYPE", nullable = false, length = 40)
    private String notificationType;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "BODY", length = 1000)
    private String body;

    @Column(name = "REFERENCE_TYPE", length = 40)
    private String referenceType;

    @Column(name = "REFERENCE_ID", length = 100)
    private String referenceId;

    @Column(name = "IS_READ", nullable = false)
    private boolean read = false;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected Notification() {}

    public Notification(Long memberId, String notificationType, String title, String body,
                        String referenceType, String referenceId) {
        this.notificationUuid = UuidManager.generateUuid();
        this.memberId = memberId;
        this.notificationType = notificationType;
        this.title = title;
        this.body = body;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.read = false;
        this.createdAt = Instant.now();
    }

    public void markRead() { this.read = true; }

    public Long getNotificationId() { return notificationId; }
    public String getNotificationUuid() { return notificationUuid; }
    public Long getMemberId() { return memberId; }
    public String getNotificationType() { return notificationType; }
    public String getTitle() { return title; }
    public String getBody() { return body; }
    public String getReferenceType() { return referenceType; }
    public String getReferenceId() { return referenceId; }
    public boolean isRead() { return read; }
    public Instant getCreatedAt() { return createdAt; }
}
