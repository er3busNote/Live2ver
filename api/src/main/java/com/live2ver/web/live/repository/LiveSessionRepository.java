package com.live2ver.web.live.repository;

import com.live2ver.web.live.domain.LiveSession;
import com.live2ver.web.live.enums.SessionStatus;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveSessionRepository extends JpaRepository<LiveSession, Long> {
    Optional<LiveSession> findTopByRoomIdAndSessionStatusOrderBySessionIdDesc(Long roomId, SessionStatus status);
    Optional<LiveSession> findTopByRoomIdOrderBySessionIdDesc(Long roomId);
    Optional<LiveSession> findByMediaRoomName(String mediaRoomName);
}
