package com.live2ver.web.live.domain;

import com.live2ver.web.common.util.UuidManager;
import com.live2ver.web.live.enums.SessionStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "LIVE_SESSION")
public class LiveSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SESSION_ID")
    private Long sessionId;

    @Column(name = "SESSION_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String sessionUuid;

    @Column(name = "ROOM_ID", nullable = false)
    private Long roomId;

    @Column(name = "MEDIA_ROOM_NAME", nullable = false, unique = true, length = 150)
    private String mediaRoomName;

    @Column(name = "MEDIA_NODE_ID", length = 100)
    private String mediaNodeId;

    @Column(name = "STARTED_AT")
    private Instant startedAt;

    @Column(name = "ENDED_AT")
    private Instant endedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "SESSION_STATUS", nullable = false, length = 20)
    private SessionStatus sessionStatus = SessionStatus.CREATED;

    @Column(name = "VIEWER_PEAK", nullable = false)
    private int viewerPeak = 0;

    @Column(name = "TOTAL_VIEW_SECONDS", nullable = false)
    private long totalViewSeconds = 0L;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected LiveSession() {}

    public LiveSession(Long roomId) {
        this.sessionUuid = UuidManager.generateUuid();
        this.roomId = roomId;
        this.mediaRoomName = "live-room-" + roomId + "-" + this.sessionUuid.substring(0, 8);
        this.sessionStatus = SessionStatus.LIVE;
        this.startedAt = Instant.now();
        this.createdAt = this.startedAt;
    }

    public void end() {
        this.sessionStatus = SessionStatus.ENDED;
        this.endedAt = Instant.now();
    }

    public void updatePeakViewer(long currentCount) {
        if (currentCount > this.viewerPeak) {
            this.viewerPeak = (int) Math.min(Integer.MAX_VALUE, currentCount);
        }
    }

    public Long getSessionId() { return sessionId; }
    public String getSessionUuid() { return sessionUuid; }
    public Long getRoomId() { return roomId; }
    public String getMediaRoomName() { return mediaRoomName; }
    public String getMediaNodeId() { return mediaNodeId; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getEndedAt() { return endedAt; }
    public SessionStatus getSessionStatus() { return sessionStatus; }
    public int getViewerPeak() { return viewerPeak; }
    public long getTotalViewSeconds() { return totalViewSeconds; }
    public Instant getCreatedAt() { return createdAt; }
}
