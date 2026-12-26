package com.live2ver.web.notification.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.notification.domain.Notification;
import com.live2ver.web.notification.service.NotificationService;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/notifications")
public class NotificationController {
    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public ApiResponse<List<Notification>> list() {
        return ApiResponse.ok(notificationService.getMyNotifications(SecurityUtils.getCurrentMemberId()));
    }

    @GetMapping("/unread-count")
    public ApiResponse<Map<String, Long>> unreadCount() {
        return ApiResponse.ok(Map.of("unreadCount",
            notificationService.getUnreadCount(SecurityUtils.getCurrentMemberId())));
    }

    @PatchMapping("/{notificationId}/read")
    public ApiResponse<Void> markRead(@PathVariable Long notificationId) {
        notificationService.markRead(SecurityUtils.getCurrentMemberId(), notificationId);
        return ApiResponse.okMessage("읽음 처리되었습니다.");
    }
}
