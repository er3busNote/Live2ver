package com.live2ver.web.live.dto;

import com.live2ver.web.live.domain.LiveRoom;
import com.live2ver.web.live.domain.LiveSession;
import java.time.Instant;

public record LiveRoomResponse(
    Long roomId,
    String roomUuid,
    Long hostId,
    String title,
    String description,
    Long categoryId,
    String thumbnailUrl,
    String visibility,
    String roomStatus,
    int maxGuestCount,
    Long activeSessionId,
    String activeSessionUuid,
    String mediaRoomName,
    long viewerCount,
    Instant createdAt,
    Instant updatedAt
) {
    public static LiveRoomResponse from(LiveRoom room, LiveSession session, long viewerCount) {
        return new LiveRoomResponse(
            room.getRoomId(),
            room.getRoomUuid(),
            room.getHostId(),
            room.getTitle(),
            room.getDescription(),
            room.getCategoryId(),
            room.getThumbnailUrl(),
            room.getVisibility().name(),
            room.getRoomStatus().name(),
            room.getMaxGuestCount(),
            session == null ? null : session.getSessionId(),
            session == null ? null : session.getSessionUuid(),
            session == null ? null : session.getMediaRoomName(),
            viewerCount,
            room.getCreatedAt(),
            room.getUpdatedAt()
        );
    }
}
