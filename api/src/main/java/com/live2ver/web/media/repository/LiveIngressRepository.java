package com.live2ver.web.media.repository;

import com.live2ver.web.media.domain.LiveIngress;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveIngressRepository extends JpaRepository<LiveIngress, Long> {
    Optional<LiveIngress> findBySessionId(Long sessionId);
}
