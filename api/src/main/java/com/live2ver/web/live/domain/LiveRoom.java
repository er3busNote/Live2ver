package com.live2ver.web.live.domain;

import com.live2ver.web.common.util.UuidManager;
import com.live2ver.web.live.enums.RoomStatus;
import com.live2ver.web.live.enums.RoomVisibility;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "LIVE_ROOM")
public class LiveRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ROOM_ID")
    private Long roomId;

    @Column(name = "ROOM_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String roomUuid;

    @Column(name = "HOST_ID", nullable = false)
    private Long hostId;

    @Column(name = "TITLE", nullable = false, length = 200)
    private String title;

    @Column(name = "DESCRIPTION", length = 2000)
    private String description;

    @Column(name = "CATEGORY_ID")
    private Long categoryId;

    @Column(name = "THUMBNAIL_URL", length = 1000)
    private String thumbnailUrl;

    @Enumerated(EnumType.STRING)
    @Column(name = "VISIBILITY", nullable = false, length = 20)
    private RoomVisibility visibility = RoomVisibility.PUBLIC;

    @Enumerated(EnumType.STRING)
    @Column(name = "ROOM_STATUS", nullable = false, length = 20)
    private RoomStatus roomStatus = RoomStatus.READY;

    @Column(name = "MAX_GUEST_COUNT", nullable = false)
    private int maxGuestCount = 4;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    protected LiveRoom() {}

    public LiveRoom(Long hostId, String title, String description, Long categoryId, String thumbnailUrl,
                    RoomVisibility visibility, int maxGuestCount) {
        this.roomUuid = UuidManager.generateUuid();
        this.hostId = hostId;
        this.title = title;
        this.description = description;
        this.categoryId = categoryId;
        this.thumbnailUrl = thumbnailUrl;
        this.visibility = visibility == null ? RoomVisibility.PUBLIC : visibility;
        this.roomStatus = RoomStatus.READY;
        this.maxGuestCount = maxGuestCount <= 0 ? 4 : Math.min(maxGuestCount, 12);
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    @PreUpdate
    void onUpdate() { this.updatedAt = Instant.now(); }

    public void updateInfo(String title, String description, Long categoryId, String thumbnailUrl, RoomVisibility visibility) {
        if (title != null && !title.isBlank()) this.title = title;
        if (description != null) this.description = description;
        if (categoryId != null) this.categoryId = categoryId;
        if (thumbnailUrl != null) this.thumbnailUrl = thumbnailUrl;
        if (visibility != null) this.visibility = visibility;
    }

    public void markLive() { this.roomStatus = RoomStatus.LIVE; }
    public void markEnded() { this.roomStatus = RoomStatus.ENDED; }
    public void lock() { this.roomStatus = RoomStatus.LOCKED; }

    public Long getRoomId() { return roomId; }
    public String getRoomUuid() { return roomUuid; }
    public Long getHostId() { return hostId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Long getCategoryId() { return categoryId; }
    public String getThumbnailUrl() { return thumbnailUrl; }
    public RoomVisibility getVisibility() { return visibility; }
    public RoomStatus getRoomStatus() { return roomStatus; }
    public int getMaxGuestCount() { return maxGuestCount; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
