package com.live2ver.web.member.dto;

import com.live2ver.web.member.enums.DeviceType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RegisterDeviceRequest(
    @NotBlank(message = "deviceUuid는 필수입니다.") String deviceUuid,
    @NotNull(message = "deviceType은 필수입니다.") DeviceType deviceType,
    String pushToken
) {}
