package com.live2ver.web.live.dto;

import com.live2ver.web.live.enums.RoomVisibility;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateLiveRoomRequest(
    @NotBlank(message = "방송 제목은 필수입니다.") @Size(max = 200) String title,
    @Size(max = 2000) String description,
    Long categoryId,
    @Size(max = 1000) String thumbnailUrl,
    RoomVisibility visibility,
    Integer maxGuestCount
) {}
