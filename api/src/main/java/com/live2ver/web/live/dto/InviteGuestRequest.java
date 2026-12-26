package com.live2ver.web.live.dto;

import jakarta.validation.constraints.NotNull;

public record InviteGuestRequest(
    @NotNull(message = "memberId는 필수입니다.") Long memberId,
    Integer seatNo
) {}
