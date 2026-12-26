package com.live2ver.web.domain.video.entity;

import com.live2ver.web.domain.user.entity.User;
import com.live2ver.web.domain.video.type.ReactionType;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "VIDEO_REACTION", indexes = {
    @Index(name = "FK_USER_TO_VIDEO_REACTION", columnList = "US_ID"),
    @Index(name = "FK_VIDEO_TO_VIDEO_REACTION", columnList = "VDO_ID")
})
public class VideoReaction implements Serializable {
    @Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "US_ID", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_USER_TO_VIDEO_REACTION")) private User user;
    @Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "VDO_ID", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_VIDEO_TO_VIDEO_REACTION")) private Video video;
    @Enumerated(EnumType.STRING) @Column(name = "TYPE", nullable = false) private ReactionType type;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    protected VideoReaction() {}
}
