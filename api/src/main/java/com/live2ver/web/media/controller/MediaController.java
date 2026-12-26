package com.live2ver.web.media.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.media.domain.LiveIngress;
import com.live2ver.web.media.domain.LiveRecording;
import com.live2ver.web.media.dto.MediaTokenResponse;
import com.live2ver.web.media.service.MediaService;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/media")
public class MediaController {
    private final MediaService mediaService;

    public MediaController(MediaService mediaService) {
        this.mediaService = mediaService;
    }

    @PostMapping("/live/{sessionId}/token")
    public ApiResponse<MediaTokenResponse> issueToken(@PathVariable Long sessionId) {
        return ApiResponse.ok(mediaService.issueJoinToken(sessionId, SecurityUtils.getCurrentMember()));
    }

    @PostMapping("/live/{sessionId}/ingress")
    public ApiResponse<LiveIngress> createIngress(@PathVariable Long sessionId) {
        return ApiResponse.ok("RTMP 인입이 생성되었습니다.",
            mediaService.createIngress(SecurityUtils.getCurrentMemberId(), sessionId));
    }

    @DeleteMapping("/live/{sessionId}/ingress")
    public ApiResponse<Void> deleteIngress(@PathVariable Long sessionId) {
        mediaService.deleteIngress(SecurityUtils.getCurrentMemberId(), sessionId);
        return ApiResponse.okMessage("RTMP 인입이 종료되었습니다.");
    }

    @PostMapping("/live/{sessionId}/recording/start")
    public ApiResponse<LiveRecording> startRecording(@PathVariable Long sessionId) {
        return ApiResponse.ok("녹화가 시작되었습니다.",
            mediaService.startRecording(SecurityUtils.getCurrentMemberId(), sessionId));
    }

    @PostMapping("/live/{sessionId}/recording/stop")
    public ApiResponse<LiveRecording> stopRecording(@PathVariable Long sessionId) {
        return ApiResponse.ok("녹화가 종료되었습니다.",
            mediaService.stopRecording(SecurityUtils.getCurrentMemberId(), sessionId));
    }

    @PostMapping("/webhooks/livekit")
    public ApiResponse<Void> webhook(
        @RequestHeader(value = "Authorization", required = false) String authHeader,
        @RequestBody Map<String, Object> payload
    ) {
        mediaService.handleWebhook(authHeader, payload);
        return ApiResponse.okMessage("웹훅이 수신되었습니다.");
    }
}
