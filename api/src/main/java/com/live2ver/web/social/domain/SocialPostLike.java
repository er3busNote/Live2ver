package com.live2ver.web.social.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "SOCIAL_POST_LIKE")
@IdClass(SocialPostLike.Id.class)
public class SocialPostLike {
    @jakarta.persistence.Id
    @Column(name = "POST_ID")
    private Long postId;

    @jakarta.persistence.Id
    @Column(name = "MEMBER_ID")
    private Long memberId;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected SocialPostLike() {}

    public SocialPostLike(Long postId, Long memberId) {
        this.postId = postId;
        this.memberId = memberId;
        this.createdAt = Instant.now();
    }

    public static class Id implements Serializable {
        private Long postId;
        private Long memberId;
        public Id() {}
        public Id(Long postId, Long memberId) { this.postId = postId; this.memberId = memberId; }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id that)) return false;
            return Objects.equals(postId, that.postId) && Objects.equals(memberId, that.memberId);
        }
        @Override public int hashCode() { return Objects.hash(postId, memberId); }
    }
}
