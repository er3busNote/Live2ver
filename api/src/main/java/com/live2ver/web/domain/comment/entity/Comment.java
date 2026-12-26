package com.live2ver.web.domain.comment.entity;

import com.live2ver.web.domain.user.entity.User;
import com.live2ver.web.domain.video.entity.Video;
import com.live2ver.web.global.common.uuid.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "COMMENT", indexes = {
    @Index(name = "FK_USER_TO_COMMENT", columnList = "US_ID"),
    @Index(name = "FK_VIDEO_TO_COMMENT", columnList = "VDO_ID")
})
public class Comment {
    @Id @Column(name = "CMT_ID", length = 32) private String id;
    @Column(name = "PRT_ID", length = 32) private String parentId;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "US_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_USER_TO_COMMENT")) private User user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "VDO_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_VIDEO_TO_COMMENT")) private Video video;
    @Column(name = "VAL", nullable = false) private String value;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "PRT_ID", insertable = false, updatable = false, foreignKey = @ForeignKey(value = ConstraintMode.NO_CONSTRAINT)) private Comment parent;
    @OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true) private List<Comment> replies = new ArrayList<>();
    @OneToMany(mappedBy = "comment", cascade = CascadeType.ALL, orphanRemoval = true) private List<CommentReaction> reactions = new ArrayList<>();
    protected Comment() {}
    @PrePersist void generateCommentId() { if (id == null) id = UuidManager.generateId(); createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void updateComment() { updatedAt = Instant.now(); }
}
