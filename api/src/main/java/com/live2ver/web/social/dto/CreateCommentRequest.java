package com.live2ver.web.social.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(
    @NotBlank(message = "댓글 내용은 필수입니다.") @Size(max = 1000) String content
) {}
