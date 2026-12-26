package com.live2ver.web.live.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.live.domain.LiveCategory;
import com.live2ver.web.live.domain.LiveGuest;
import com.live2ver.web.live.dto.*;
import com.live2ver.web.live.service.LiveService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/live")
public class LiveController {
    private final LiveService liveService;

    public LiveController(LiveService liveService) {
        this.liveService = liveService;
    }

    @GetMapping("/categories")
    public ApiResponse<List<LiveCategory>> getCategories() {
        return ApiResponse.ok(liveService.getCategories());
    }

    @PostMapping("/rooms")
    public ResponseEntity<ApiResponse<LiveRoomResponse>> createRoom(@Valid @RequestBody CreateLiveRoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.created("방송방이 생성되었습니다.",
                liveService.createRoom(SecurityUtils.getCurrentMemberId(), request)));
    }

    @PatchMapping("/rooms/{roomId}")
    public ApiResponse<LiveRoomResponse> updateRoom(
        @PathVariable Long roomId,
        @Valid @RequestBody UpdateLiveRoomRequest request
    ) {
        return ApiResponse.ok("방송 정보가 수정되었습니다.",
            liveService.updateRoom(SecurityUtils.getCurrentMemberId(), roomId, request));
    }

    @PostMapping("/rooms/{roomId}/start")
    public ApiResponse<LiveRoomResponse> startLive(@PathVariable Long roomId) {
        return ApiResponse.ok("방송이 시작되었습니다.",
            liveService.startLive(SecurityUtils.getCurrentMemberId(), roomId));
    }

    @PostMapping("/rooms/{roomId}/end")
    public ApiResponse<LiveRoomResponse> endLive(@PathVariable Long roomId) {
        return ApiResponse.ok("방송이 종료되었습니다.",
            liveService.endLive(SecurityUtils.getCurrentMemberId(), roomId, SecurityUtils.isAdmin()));
    }

    @GetMapping("/rooms/{roomId}")
    public ApiResponse<LiveRoomResponse> getRoom(@PathVariable Long roomId) {
        return ApiResponse.ok(liveService.getRoom(roomId));
    }

    @GetMapping("/rooms")
    public ApiResponse<List<LiveRoomResponse>> listRooms(
        @RequestParam(required = false) String status,
        @RequestParam(required = false) Long categoryId
    ) {
        return ApiResponse.ok(liveService.listRooms(status, categoryId));
    }

    @PostMapping("/rooms/{roomId}/join")
    public ApiResponse<Map<String, Object>> joinRoom(@PathVariable Long roomId) {
        return ApiResponse.ok(liveService.joinRoom(SecurityUtils.getCurrentMemberId(), roomId));
    }

    @PostMapping("/rooms/{roomId}/leave")
    public ApiResponse<Map<String, Object>> leaveRoom(@PathVariable Long roomId) {
        return ApiResponse.ok(liveService.leaveRoom(SecurityUtils.getCurrentMemberId(), roomId));
    }

    @PostMapping("/rooms/{roomId}/invite")
    public ApiResponse<LiveGuest> inviteGuest(
        @PathVariable Long roomId,
        @Valid @RequestBody InviteGuestRequest request
    ) {
        return ApiResponse.ok("게스트를 초대했습니다.",
            liveService.inviteGuest(SecurityUtils.getCurrentMemberId(), roomId, request));
    }

    @PostMapping("/rooms/{roomId}/guests/{memberId}/accept")
    public ApiResponse<LiveGuest> acceptGuest(@PathVariable Long roomId, @PathVariable Long memberId) {
        return ApiResponse.ok("초대를 수락했습니다.",
            liveService.acceptGuest(SecurityUtils.getCurrentMemberId(), roomId, memberId));
    }

    @PostMapping("/rooms/{roomId}/guests/{memberId}/reject")
    public ApiResponse<LiveGuest> rejectGuest(@PathVariable Long roomId, @PathVariable Long memberId) {
        return ApiResponse.ok("초대를 거절했습니다.",
            liveService.rejectGuest(SecurityUtils.getCurrentMemberId(), roomId, memberId));
    }

    @DeleteMapping("/rooms/{roomId}/guests/{memberId}")
    public ApiResponse<Void> removeGuest(@PathVariable Long roomId, @PathVariable Long memberId) {
        liveService.removeGuest(SecurityUtils.getCurrentMemberId(), roomId, memberId);
        return ApiResponse.okMessage("게스트가 퇴장 처리되었습니다.");
    }

    @PostMapping("/rooms/{roomId}/moderators")
    public ApiResponse<Void> addModerator(
        @PathVariable Long roomId,
        @Valid @RequestBody ModeratorRequest request
    ) {
        liveService.addModerator(SecurityUtils.getCurrentMemberId(), roomId, request.memberId());
        return ApiResponse.okMessage("모더레이터로 지정되었습니다.");
    }

    @DeleteMapping("/rooms/{roomId}/moderators/{memberId}")
    public ApiResponse<Void> removeModerator(@PathVariable Long roomId, @PathVariable Long memberId) {
        liveService.removeModerator(SecurityUtils.getCurrentMemberId(), roomId, memberId);
        return ApiResponse.okMessage("모더레이터가 해제되었습니다.");
    }
}
