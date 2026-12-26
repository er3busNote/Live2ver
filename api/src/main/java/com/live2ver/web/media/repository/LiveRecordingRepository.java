package com.live2ver.web.media.repository;

import com.live2ver.web.media.domain.LiveRecording;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveRecordingRepository extends JpaRepository<LiveRecording, Long> {
    Optional<LiveRecording> findTopBySessionIdAndRecordingStatusOrderByRecordingIdDesc(Long sessionId, String status);
    List<LiveRecording> findBySessionId(Long sessionId);
}
