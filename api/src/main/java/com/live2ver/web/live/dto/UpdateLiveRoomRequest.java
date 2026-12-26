package com.live2ver.web.live.dto;

import com.live2ver.web.live.enums.RoomVisibility;
import jakarta.validation.constraints.Size;

public record UpdateLiveRoomRequest(
    @Size(max = 200) String title,
    @Size(max = 2000) String description,
    Long categoryId,
    @Size(max = 1000) String thumbnailUrl,
    RoomVisibility visibility
) {}
