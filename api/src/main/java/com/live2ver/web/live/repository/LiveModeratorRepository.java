package com.live2ver.web.live.repository;

import com.live2ver.web.live.domain.LiveModerator;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveModeratorRepository extends JpaRepository<LiveModerator, LiveModerator.LiveModeratorId> {
    List<LiveModerator> findBySessionId(Long sessionId);
    boolean existsBySessionIdAndMemberId(Long sessionId, Long memberId);
}
