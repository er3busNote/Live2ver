package com.live2ver.web.chat.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateChatRequest(
    String clientMessageId,
    String messageType,
    @NotBlank(message = "메시지 내용은 필수입니다.") @Size(max = 2000) String content
) {}
