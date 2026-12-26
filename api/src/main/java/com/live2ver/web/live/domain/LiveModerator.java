package com.live2ver.web.live.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "LIVE_MODERATOR")
@IdClass(LiveModerator.LiveModeratorId.class)
public class LiveModerator {
    @Id
    @Column(name = "SESSION_ID")
    private Long sessionId;

    @Id
    @Column(name = "MEMBER_ID")
    private Long memberId;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected LiveModerator() {}

    public LiveModerator(Long sessionId, Long memberId) {
        this.sessionId = sessionId;
        this.memberId = memberId;
        this.createdAt = Instant.now();
    }

    public Long getSessionId() { return sessionId; }
    public Long getMemberId() { return memberId; }
    public Instant getCreatedAt() { return createdAt; }

    public static class LiveModeratorId implements Serializable {
        private Long sessionId;
        private Long memberId;

        public LiveModeratorId() {}
        public LiveModeratorId(Long sessionId, Long memberId) {
            this.sessionId = sessionId;
            this.memberId = memberId;
        }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof LiveModeratorId that)) return false;
            return Objects.equals(sessionId, that.sessionId) && Objects.equals(memberId, that.memberId);
        }
        @Override public int hashCode() { return Objects.hash(sessionId, memberId); }
    }
}
