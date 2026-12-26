package com.live2ver.web.payment.dto;

import jakarta.validation.constraints.NotBlank;

public record ConfirmPaymentRequest(
    @NotBlank(message = "orderUuid는 필수입니다.") String orderUuid,
    @NotBlank(message = "providerTransactionId는 필수입니다.") String providerTransactionId
) {}
