package com.live2ver.web.social.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SOCIAL_POST_COMMENT")
public class SocialPostComment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "COMMENT_ID")
    private Long commentId;

    @Column(name = "POST_ID", nullable = false)
    private Long postId;

    @Column(name = "AUTHOR_ID", nullable = false)
    private Long authorId;

    @Column(name = "CONTENT", nullable = false, length = 1000)
    private String content;

    @Column(name = "COMMENT_STATUS", nullable = false, length = 20)
    private String commentStatus = "ACTIVE";

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected SocialPostComment() {}

    public SocialPostComment(Long postId, Long authorId, String content) {
        this.postId = postId;
        this.authorId = authorId;
        this.content = content;
        this.commentStatus = "ACTIVE";
        this.createdAt = Instant.now();
    }

    public Long getCommentId() { return commentId; }
    public Long getPostId() { return postId; }
    public Long getAuthorId() { return authorId; }
    public String getContent() { return content; }
    public String getCommentStatus() { return commentStatus; }
    public Instant getCreatedAt() { return createdAt; }
}
