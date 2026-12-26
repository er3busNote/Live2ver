package com.live2ver.web.domain.comment.entity;

import com.live2ver.web.domain.user.entity.User;
import com.live2ver.web.domain.video.type.ReactionType;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "COMMENT_REACTION", indexes = {
    @Index(name = "FK_USER_TO_COMMENT_REACTION", columnList = "US_ID"),
    @Index(name = "FK_COMMENT_TO_COMMENT_REACTION", columnList = "CMT_ID")
})
public class CommentReaction implements Serializable {
    @Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "US_ID", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_USER_TO_COMMENT_REACTION")) private User user;
    @Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "CMT_ID", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_COMMENT_TO_COMMENT_REACTION")) private Comment comment;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private ReactionType type;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    protected CommentReaction() {}
}
