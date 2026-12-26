package com.live2ver.web.domain.playlist.entity;

import com.live2ver.web.domain.user.entity.User;
import com.live2ver.web.global.common.uuid.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PLAYLIST", indexes = @Index(name = "FK_USER_TO_PLAYLIST", columnList = "US_ID"))
public class Playlist {
    @Id @Column(name = "PLST_ID", length = 32) private String id;
    @Column(name = "NM", nullable = false) private String name;
    @Column(name = "DSC", nullable = false) private String description;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "US_ID", nullable = false, foreignKey = @ForeignKey(name = "FK_USER_TO_PLAYLIST")) private User user;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    @OneToMany(mappedBy = "playlist", cascade = CascadeType.ALL, orphanRemoval = true) private List<PlaylistVideo> playlistVideos = new ArrayList<>();
    protected Playlist() {}
    public Playlist(String name, String description, User user) { this.name = name; this.description = description; this.user = user; }
    @PrePersist void generatePlaylistId() { if (id == null) id = UuidManager.generateId(); createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void updatePlaylist() { updatedAt = Instant.now(); }
}
