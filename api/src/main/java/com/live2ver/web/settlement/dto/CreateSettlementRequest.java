package com.live2ver.web.settlement.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;

public record CreateSettlementRequest(
    @Min(value = 1, message = "출금 요청 금액은 1 이상이어야 합니다.") long amount,
    @NotBlank(message = "계좌 정보는 필수입니다.") String bankAccountInfo
) {}
