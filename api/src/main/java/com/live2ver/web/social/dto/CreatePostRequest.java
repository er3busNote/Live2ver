package com.live2ver.web.social.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(
    @NotBlank(message = "내용은 필수입니다.") @Size(max = 2000) String content,
    @Size(max = 1000) String mediaUrl
) {}
