package com.live2ver.web.creator.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.creator.domain.CreatorEarning;
import com.live2ver.web.creator.service.CreatorService;
import com.live2ver.web.settlement.domain.Settlement;
import com.live2ver.web.settlement.dto.CreateSettlementRequest;
import com.live2ver.web.settlement.service.SettlementService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/creators/me")
public class CreatorController {
    private final CreatorService creatorService;
    private final SettlementService settlementService;

    public CreatorController(CreatorService creatorService, SettlementService settlementService) {
        this.creatorService = creatorService;
        this.settlementService = settlementService;
    }

    @GetMapping("/earnings")
    public ApiResponse<List<CreatorEarning>> getEarnings() {
        return ApiResponse.ok(creatorService.getMyEarnings(SecurityUtils.getCurrentMemberId()));
    }

    @GetMapping("/settlements")
    public ApiResponse<List<Settlement>> getSettlements() {
        return ApiResponse.ok(settlementService.getMySettlements(SecurityUtils.getCurrentMemberId()));
    }

    @PostMapping("/settlements")
    public ResponseEntity<ApiResponse<Settlement>> requestSettlement(@Valid @RequestBody CreateSettlementRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.created("정산 출금 신청이 접수되었습니다.",
                settlementService.requestSettlement(SecurityUtils.getCurrentMemberId(), request)));
    }

    @GetMapping("/dashboard")
    public ApiResponse<Map<String, Object>> getDashboard() {
        return ApiResponse.ok(creatorService.getDashboard(SecurityUtils.getCurrentMemberId()));
    }
}
