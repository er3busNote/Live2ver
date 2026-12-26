package com.live2ver.web.chat.dto;

import jakarta.validation.constraints.NotNull;

public record ChatBanRequest(
    @NotNull(message = "memberId는 필수입니다.") Long memberId,
    String reason,
    Long durationMinutes
) {}
