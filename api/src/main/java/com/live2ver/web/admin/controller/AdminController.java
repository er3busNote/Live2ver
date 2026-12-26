package com.live2ver.web.admin.controller;

import com.live2ver.web.admin.domain.AdminLog;
import com.live2ver.web.admin.service.AdminService;
import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.live.dto.LiveRoomResponse;
import com.live2ver.web.member.dto.MemberResponse;
import com.live2ver.web.moderation.domain.Report;
import com.live2ver.web.moderation.domain.Sanction;
import com.live2ver.web.settlement.domain.Settlement;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {
    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/members")
    public ApiResponse<List<MemberResponse>> listMembers() {
        return ApiResponse.ok(adminService.listMembers());
    }

    @GetMapping("/live/rooms")
    public ApiResponse<List<LiveRoomResponse>> listRooms() {
        return ApiResponse.ok(adminService.listLiveRooms());
    }

    @PostMapping("/live/rooms/{roomId}/end")
    public ApiResponse<LiveRoomResponse> forceEndLive(
        @PathVariable Long roomId,
        @RequestBody(required = false) Map<String, String> body
    ) {
        String reason = body == null ? "관리자 종료" : body.getOrDefault("reason", "관리자 종료");
        return ApiResponse.ok("방송이 강제 종료되었습니다.",
            adminService.forceEndLive(SecurityUtils.getCurrentMemberId(), roomId, reason));
    }

    @GetMapping("/reports")
    public ApiResponse<List<Report>> listReports(@RequestParam(required = false) String status) {
        return ApiResponse.ok(adminService.listReports(status));
    }

    @PostMapping("/reports/{reportId}/resolve")
    public ApiResponse<Report> resolveReport(@PathVariable Long reportId, @RequestBody Map<String, String> body) {
        return ApiResponse.ok(adminService.resolveReport(
            SecurityUtils.getCurrentMemberId(),
            reportId,
            body.getOrDefault("status", "RESOLVED"),
            body.getOrDefault("note", "")
        ));
    }

    @PostMapping("/members/{memberId}/sanctions")
    public ApiResponse<Sanction> sanctionMember(@PathVariable Long memberId, @RequestBody Map<String, Object> body) {
        Long reportId = body.get("reportId") == null ? null : Long.valueOf(String.valueOf(body.get("reportId")));
        Long durationDays = body.get("durationDays") == null ? null : Long.valueOf(String.valueOf(body.get("durationDays")));
        return ApiResponse.ok(adminService.sanctionMember(
            SecurityUtils.getCurrentMemberId(),
            memberId,
            String.valueOf(body.getOrDefault("sanctionType", "WARNING")),
            String.valueOf(body.getOrDefault("reason", "")),
            reportId,
            durationDays
        ));
    }

    @GetMapping("/settlements")
    public ApiResponse<List<Settlement>> listSettlements() {
        return ApiResponse.ok(adminService.listSettlements());
    }

    @PostMapping("/settlements/{settlementId}/approve")
    public ApiResponse<Settlement> approveSettlement(
        @PathVariable Long settlementId,
        @RequestBody(required = false) Map<String, String> body
    ) {
        String note = body == null ? "승인 완료" : body.getOrDefault("note", "승인 완료");
        return ApiResponse.ok("정산이 승인되었습니다.",
            adminService.approveSettlement(SecurityUtils.getCurrentMemberId(), settlementId, note));
    }

    @PostMapping("/settlements/{settlementId}/reject")
    public ApiResponse<Settlement> rejectSettlement(
        @PathVariable Long settlementId,
        @RequestBody(required = false) Map<String, String> body
    ) {
        String note = body == null ? "반려" : body.getOrDefault("note", "반려");
        return ApiResponse.ok("정산이 반려되었습니다.",
            adminService.rejectSettlement(SecurityUtils.getCurrentMemberId(), settlementId, note));
    }

    @GetMapping("/outbox/stats")
    public ApiResponse<Map<String, Object>> outboxStats() {
        return ApiResponse.ok(adminService.getOutboxStats());
    }

    @GetMapping("/logs")
    public ApiResponse<List<AdminLog>> logs() {
        return ApiResponse.ok(adminService.listLogs());
    }
}
