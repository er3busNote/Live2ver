package com.live2ver.web.social.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "MEMBER_FOLLOW")
@IdClass(MemberFollow.Id.class)
public class MemberFollow {
    @jakarta.persistence.Id
    @Column(name = "FOLLOWER_ID")
    private Long followerId;

    @jakarta.persistence.Id
    @Column(name = "FOLLOWING_ID")
    private Long followingId;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected MemberFollow() {}

    public MemberFollow(Long followerId, Long followingId) {
        this.followerId = followerId;
        this.followingId = followingId;
        this.createdAt = Instant.now();
    }

    public Long getFollowerId() { return followerId; }
    public Long getFollowingId() { return followingId; }
    public Instant getCreatedAt() { return createdAt; }

    public static class Id implements Serializable {
        private Long followerId;
        private Long followingId;
        public Id() {}
        public Id(Long followerId, Long followingId) { this.followerId = followerId; this.followingId = followingId; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id that)) return false;
            return Objects.equals(followerId, that.followerId) && Objects.equals(followingId, that.followingId);
        }
        @Override public int hashCode() { return Objects.hash(followerId, followingId); }
    }
}
