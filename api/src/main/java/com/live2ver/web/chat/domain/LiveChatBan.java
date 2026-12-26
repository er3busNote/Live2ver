package com.live2ver.web.chat.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "LIVE_CHAT_BAN")
@IdClass(LiveChatBan.LiveChatBanId.class)
public class LiveChatBan {
    @Id
    @Column(name = "SESSION_ID")
    private Long sessionId;

    @Id
    @Column(name = "MEMBER_ID")
    private Long memberId;

    @Column(name = "REASON", length = 500)
    private String reason;

    @Column(name = "EXPIRE_AT")
    private Instant expireAt;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected LiveChatBan() {}

    public LiveChatBan(Long sessionId, Long memberId, String reason, Instant expireAt) {
        this.sessionId = sessionId;
        this.memberId = memberId;
        this.reason = reason;
        this.expireAt = expireAt;
        this.createdAt = Instant.now();
    }

    public boolean isActive() {
        return expireAt == null || expireAt.isAfter(Instant.now());
    }

    public Long getSessionId() { return sessionId; }
    public Long getMemberId() { return memberId; }
    public String getReason() { return reason; }
    public Instant getExpireAt() { return expireAt; }
    public Instant getCreatedAt() { return createdAt; }

    public static class LiveChatBanId implements Serializable {
        private Long sessionId;
        private Long memberId;

        public LiveChatBanId() {}
        public LiveChatBanId(Long sessionId, Long memberId) {
            this.sessionId = sessionId;
            this.memberId = memberId;
        }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof LiveChatBanId that)) return false;
            return Objects.equals(sessionId, that.sessionId) && Objects.equals(memberId, that.memberId);
        }
        @Override public int hashCode() { return Objects.hash(sessionId, memberId); }
    }
}
