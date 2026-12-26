package com.live2ver.web.auth.dto;

import java.util.List;

public record TokenResponse(
    String accessToken,
    String refreshToken,
    long expiresIn,
    Long memberId,
    String memberUuid,
    String nickname,
    List<String> roles
) {}
