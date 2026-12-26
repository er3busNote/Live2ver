package com.live2ver.web.member.dto;

import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @Size(min = 2, max = 50, message = "닉네임은 2~50자여야 합니다.") String nickname,
    @Size(max = 500, message = "소개는 500자 이하여야 합니다.") String bio,
    @Size(max = 1000) String profileImage,
    @Size(max = 10) String languageCode
) {}
