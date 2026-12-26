package com.live2ver.web.domain.video.entity;

import com.live2ver.web.domain.user.entity.User;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;

@Entity
@Table(name = "SUBSCRIPTION", indexes = {
    @Index(name = "FK_VIEWER_TO_SUBSCRIPTION", columnList = "VW_ID"),
    @Index(name = "FK_CREATOR_TO_SUBSCRIPTION", columnList = "CRT_ID")
})
public class Subscription implements Serializable {
    @Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "VW_ID", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_VIEWER_TO_SUBSCRIPTION")) private User viewer;
    @Id @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "CRT_ID", insertable = false, updatable = false, foreignKey = @ForeignKey(name = "FK_CREATOR_TO_SUBSCRIPTION")) private User creator;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    protected Subscription() {}
}
