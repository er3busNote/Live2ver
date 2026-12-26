package com.live2ver.web.gift.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SendGiftRequest(
    @NotNull(message = "sessionId는 필수입니다.") Long sessionId,
    @NotNull(message = "receiverId는 필수입니다.") Long receiverId,
    @NotNull(message = "giftId는 필수입니다.") Long giftId,
    @Min(value = 1, message = "수량은 1 이상이어야 합니다.") int quantity
) {}
