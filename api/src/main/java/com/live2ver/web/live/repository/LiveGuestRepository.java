package com.live2ver.web.live.repository;

import com.live2ver.web.live.domain.LiveGuest;
import com.live2ver.web.live.enums.GuestStatus;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveGuestRepository extends JpaRepository<LiveGuest, Long> {
    List<LiveGuest> findBySessionId(Long sessionId);
    Optional<LiveGuest> findBySessionIdAndMemberId(Long sessionId, Long memberId);
    boolean existsBySessionIdAndMemberIdAndGuestStatus(Long sessionId, Long memberId, GuestStatus status);
    boolean existsBySessionIdAndSeatNo(Long sessionId, int seatNo);
}
