package com.live2ver.web.domain.video.entity;

import com.live2ver.web.domain.category.entity.Category;
import com.live2ver.web.domain.comment.entity.Comment;
import com.live2ver.web.domain.playlist.entity.PlaylistVideo;
import com.live2ver.web.domain.user.entity.User;
import com.live2ver.web.domain.video.type.VideoVisibility;
import com.live2ver.web.global.common.uuid.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "VIDEO", indexes = {
    @Index(name = "FK_USER_TO_VIDEO", columnList = "US_ID"),
    @Index(name = "FK_CATEGORY_TO_VIDEO", columnList = "CAT_ID")
})
public class Video {
    @Id @Column(name = "VDO_ID", length = 32) private String id;
    @Column(name = "TITLE", nullable = false) private String title;
    @Column(name = "DSC", nullable = false) private String description;
    @Column(name = "MUX_STS") private String muxStatus;
    @Column(name = "MUX_ASST_ID", unique = true) private String muxAssetId;
    @Column(name = "MUX_UPD_ID", unique = true) private String muxUploadId;
    @Column(name = "MUX_PBCK_ID", unique = true) private String muxPlaybackId;
    @Column(name = "MUX_TRK_ID", unique = true) private String muxTrackId;
    @Column(name = "MUX_TRK_STS") private String muxTrackStatus;
    @Column(name = "THMB_URL") private String thumbnailUrl;
    @Column(name = "THMB_KEY") private String thumbnailKey;
    @Column(name = "PRVW_URL") private String previewUrl;
    @Column(name = "PRVW_KEY") private String previewKey;
    @Column(name = "DRTN", nullable = false) private int duration;
    @Enumerated(EnumType.STRING) @Column(name = "VSBL", nullable = false) private VideoVisibility visibility = VideoVisibility.PRIVATE;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "US_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_USER_TO_VIDEO")) private User user;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "CAT_ID", foreignKey = @ForeignKey(name = "FK_CATEGORY_TO_VIDEO")) private Category category;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true) private List<VideoView> videoViews = new ArrayList<>();
    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true) private List<VideoReaction> videoReactions = new ArrayList<>();
    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true) private List<Comment> comments = new ArrayList<>();
    @OneToMany(mappedBy = "video", cascade = CascadeType.ALL, orphanRemoval = true) private List<PlaylistVideo> playlistVideos = new ArrayList<>();
    protected Video() {}
    @PrePersist void generateVideoId() { if (id == null) id = UuidManager.generateId(); createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void updateVideo() { updatedAt = Instant.now(); }
}
