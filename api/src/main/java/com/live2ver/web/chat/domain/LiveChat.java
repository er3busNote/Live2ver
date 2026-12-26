package com.live2ver.web.chat.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "LIVE_CHAT")
public class LiveChat {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CHAT_ID")
    private Long chatId;

    @Column(name = "MESSAGE_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String messageUuid;

    @Column(name = "SESSION_ID", nullable = false)
    private Long sessionId;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "MESSAGE_TYPE", nullable = false, length = 20)
    private String messageType = "TEXT";

    @Column(name = "MESSAGE_CONTENT", length = 2000)
    private String messageContent;

    @Column(name = "MESSAGE_STATUS", nullable = false, length = 20)
    private String messageStatus = "NORMAL";

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected LiveChat() {}

    public LiveChat(String messageUuid, Long sessionId, Long memberId, String messageType, String messageContent) {
        this.messageUuid = (messageUuid == null || messageUuid.isBlank()) ? UuidManager.generateUuid() : messageUuid;
        this.sessionId = sessionId;
        this.memberId = memberId;
        this.messageType = (messageType == null || messageType.isBlank()) ? "TEXT" : messageType;
        this.messageContent = messageContent;
        this.messageStatus = "NORMAL";
        this.createdAt = Instant.now();
    }

    public void delete() {
        this.messageStatus = "DELETED";
    }

    public Long getChatId() { return chatId; }
    public String getMessageUuid() { return messageUuid; }
    public Long getSessionId() { return sessionId; }
    public Long getMemberId() { return memberId; }
    public String getMessageType() { return messageType; }
    public String getMessageContent() { return messageContent; }
    public String getMessageStatus() { return messageStatus; }
    public Instant getCreatedAt() { return createdAt; }
}
