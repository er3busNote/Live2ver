package com.live2ver.web.auth.dto;

import com.live2ver.web.member.enums.DeviceType;
import jakarta.validation.constraints.NotBlank;

public record SocialLoginRequest(
    @NotBlank(message = "providerUserId는 필수입니다.") String providerUserId,
    String email,
    String nickname,
    String deviceUuid,
    DeviceType deviceType
) {}
