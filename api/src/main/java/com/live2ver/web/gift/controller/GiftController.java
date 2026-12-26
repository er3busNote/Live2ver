package com.live2ver.web.gift.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.gift.domain.GiftItem;
import com.live2ver.web.gift.domain.GiftSend;
import com.live2ver.web.gift.dto.SendGiftRequest;
import com.live2ver.web.gift.service.GiftService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/gifts")
public class GiftController {
    private final GiftService giftService;

    public GiftController(GiftService giftService) {
        this.giftService = giftService;
    }

    @GetMapping
    public ApiResponse<List<GiftItem>> listGifts() {
        return ApiResponse.ok(giftService.listGifts());
    }

    @PostMapping("/send")
    public ApiResponse<GiftSend> sendGift(
        @RequestHeader("Idempotency-Key") String idempotencyKey,
        @Valid @RequestBody SendGiftRequest request
    ) {
        return ApiResponse.ok("선물을 전송했습니다.",
            giftService.sendGift(SecurityUtils.getCurrentMemberId(), idempotencyKey, request));
    }
}
