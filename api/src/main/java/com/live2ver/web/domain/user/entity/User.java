package com.live2ver.web.domain.user.entity;

import com.live2ver.web.domain.comment.entity.Comment;
import com.live2ver.web.domain.comment.entity.CommentReaction;
import com.live2ver.web.domain.playlist.entity.Playlist;
import com.live2ver.web.domain.video.entity.Subscription;
import com.live2ver.web.domain.video.entity.Video;
import com.live2ver.web.domain.video.entity.VideoReaction;
import com.live2ver.web.domain.video.entity.VideoView;
import com.live2ver.web.global.common.uuid.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "USER", uniqueConstraints = @UniqueConstraint(name = "UK_ID", columnNames = "ID"))
public class User {
    @Id @Column(name = "US_ID", length = 32) private String id;
    @Column(name = "ID", nullable = false, unique = true) private String username;
    @Column(name = "PWD", nullable = false) private String password;
    @Column(name = "NM", nullable = false) private String name;
    @Column(name = "BNNR_URL") private String bannerUrl;
    @Column(name = "BNNR_KEY") private String bannerKey;
    @Column(name = "IMG_URL") private String imageUrl;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true) private List<Playlist> playlists = new ArrayList<>();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true) private List<Video> videos = new ArrayList<>();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true) private List<Comment> comments = new ArrayList<>();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true) private List<VideoView> videoViews = new ArrayList<>();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true) private List<VideoReaction> videoReactions = new ArrayList<>();
    @OneToMany(mappedBy = "viewer", cascade = CascadeType.ALL, orphanRemoval = true) private List<Subscription> subscriptions = new ArrayList<>();
    @OneToMany(mappedBy = "creator", cascade = CascadeType.ALL, orphanRemoval = true) private List<Subscription> subscribers = new ArrayList<>();
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true) private List<CommentReaction> commentReactions = new ArrayList<>();

    protected User() {}
    public User(String username, String password, String name) { this.username = username; this.password = password; this.name = name; }
    @PrePersist void generateUserId() { if (id == null) id = UuidManager.generateId(); createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void updateUser() { updatedAt = Instant.now(); }
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getName() { return name; }
    public String getBannerUrl() { return bannerUrl; }
    public String getBannerKey() { return bannerKey; }
    public String getImageUrl() { return imageUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
