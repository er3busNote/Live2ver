package com.live2ver.web.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record VerifyRequest(
    @NotBlank(message = "대상 값은 필수입니다.") String target,
    @NotBlank(message = "인증 코드는 필수입니다.") String code
) {}
