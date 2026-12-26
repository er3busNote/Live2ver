package com.live2ver.web.social.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SOCIAL_POST")
public class SocialPost {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "POST_ID")
    private Long postId;

    @Column(name = "POST_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String postUuid;

    @Column(name = "AUTHOR_ID", nullable = false)
    private Long authorId;

    @Column(name = "CONTENT", nullable = false, length = 2000)
    private String content;

    @Column(name = "MEDIA_URL", length = 1000)
    private String mediaUrl;

    @Column(name = "POST_STATUS", nullable = false, length = 20)
    private String postStatus = "ACTIVE";

    @Column(name = "LIKE_COUNT", nullable = false)
    private int likeCount = 0;

    @Column(name = "COMMENT_COUNT", nullable = false)
    private int commentCount = 0;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    protected SocialPost() {}

    public SocialPost(Long authorId, String content, String mediaUrl) {
        this.postUuid = UuidManager.generateUuid();
        this.authorId = authorId;
        this.content = content;
        this.mediaUrl = mediaUrl;
        this.postStatus = "ACTIVE";
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    void onUpdate() { this.updatedAt = Instant.now(); }

    public void incrementLike() { this.likeCount++; }
    public void incrementComment() { this.commentCount++; }

    public Long getPostId() { return postId; }
    public String getPostUuid() { return postUuid; }
    public Long getAuthorId() { return authorId; }
    public String getContent() { return content; }
    public String getMediaUrl() { return mediaUrl; }
    public String getPostStatus() { return postStatus; }
    public int getLikeCount() { return likeCount; }
    public int getCommentCount() { return commentCount; }
    public Instant getCreatedAt() { return createdAt; }
}
