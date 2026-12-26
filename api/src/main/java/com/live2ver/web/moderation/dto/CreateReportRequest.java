package com.live2ver.web.moderation.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateReportRequest(
    @NotBlank(message = "targetType은 필수입니다.") String targetType,
    @NotBlank(message = "targetId는 필수입니다.") String targetId,
    @NotBlank(message = "reasonCode는 필수입니다.") String reasonCode,
    String description
) {}
