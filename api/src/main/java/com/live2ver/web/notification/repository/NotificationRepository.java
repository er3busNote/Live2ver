package com.live2ver.web.notification.repository;

import com.live2ver.web.notification.domain.Notification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findByMemberIdOrderByNotificationIdDesc(Long memberId);
    long countByMemberIdAndReadFalse(Long memberId);
}
