package com.live2ver.web.notification.service;

import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.notification.domain.Notification;
import com.live2ver.web.notification.repository.NotificationRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {
    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public Notification create(Long memberId, String type, String title, String body, String refType, String refId) {
        return repository.save(new Notification(memberId, type, title, body, refType, refId));
    }

    @Transactional(readOnly = true)
    public List<Notification> getMyNotifications(Long memberId) {
        return repository.findByMemberIdOrderByNotificationIdDesc(memberId);
    }

    @Transactional(readOnly = true)
    public long getUnreadCount(Long memberId) {
        return repository.countByMemberIdAndReadFalse(memberId);
    }

    @Transactional
    public void markRead(Long memberId, Long notificationId) {
        Notification notification = repository.findById(notificationId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND));
        if (!notification.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        notification.markRead();
    }
}
