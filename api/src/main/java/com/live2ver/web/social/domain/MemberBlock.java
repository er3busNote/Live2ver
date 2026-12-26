package com.live2ver.web.social.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "MEMBER_BLOCK")
@IdClass(MemberBlock.Id.class)
public class MemberBlock {
    @jakarta.persistence.Id
    @Column(name = "BLOCKER_ID")
    private Long blockerId;

    @jakarta.persistence.Id
    @Column(name = "BLOCKED_ID")
    private Long blockedId;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected MemberBlock() {}

    public MemberBlock(Long blockerId, Long blockedId) {
        this.blockerId = blockerId;
        this.blockedId = blockedId;
        this.createdAt = Instant.now();
    }

    public Long getBlockerId() { return blockerId; }
    public Long getBlockedId() { return blockedId; }
    public Instant getCreatedAt() { return createdAt; }

    public static class Id implements Serializable {
        private Long blockerId;
        private Long blockedId;
        public Id() {}
        public Id(Long blockerId, Long blockedId) { this.blockerId = blockerId; this.blockedId = blockedId; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id that)) return false;
            return Objects.equals(blockerId, that.blockerId) && Objects.equals(blockedId, that.blockedId);
        }
        @Override public int hashCode() { return Objects.hash(blockerId, blockedId); }
    }
}
