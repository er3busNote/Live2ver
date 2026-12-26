package com.live2ver.web.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateOrderRequest(
    @NotNull(message = "productId는 필수입니다.") Long productId,
    @NotBlank(message = "provider는 필수입니다.") String provider
) {}
