package com.live2ver.web.media.service;

import com.live2ver.web.common.config.LiveKitProperties;
import com.live2ver.web.common.event.OutboxService;
import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.common.security.AuthenticatedMember;
import com.live2ver.web.common.util.UuidManager;
import com.live2ver.web.live.domain.LiveRoom;
import com.live2ver.web.live.domain.LiveSession;
import com.live2ver.web.live.enums.SessionStatus;
import com.live2ver.web.live.service.LiveService;
import com.live2ver.web.media.domain.LiveIngress;
import com.live2ver.web.media.domain.LiveRecording;
import com.live2ver.web.media.dto.MediaTokenResponse;
import com.live2ver.web.media.repository.LiveIngressRepository;
import com.live2ver.web.media.repository.LiveRecordingRepository;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;
import java.util.Map;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MediaService {
    private static final Logger log = LoggerFactory.getLogger(MediaService.class);
    private final LiveService liveService;
    private final LiveIngressRepository ingressRepository;
    private final LiveRecordingRepository recordingRepository;
    private final LiveKitProperties properties;
    private final OutboxService outboxService;

    public MediaService(
        LiveService liveService,
        LiveIngressRepository ingressRepository,
        LiveRecordingRepository recordingRepository,
        LiveKitProperties properties,
        OutboxService outboxService
    ) {
        this.liveService = liveService;
        this.ingressRepository = ingressRepository;
        this.recordingRepository = recordingRepository;
        this.properties = properties;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    public MediaTokenResponse issueJoinToken(Long sessionId, AuthenticatedMember member) {
        LiveSession session = liveService.getSessionEntity(sessionId);
        if (session.getSessionStatus() != SessionStatus.LIVE) {
            throw new BusinessException(ErrorCode.LIVE_NOT_ACTIVE);
        }
        boolean canPublish = liveService.canPublish(sessionId, member.memberId());
        String identity = member.memberUuid();
        Instant now = Instant.now();
        Instant exp = now.plusSeconds(properties.getTokenTtlSeconds());

        Map<String, Object> videoGrant = Map.of(
            "roomJoin", true,
            "room", session.getMediaRoomName(),
            "canPublish", canPublish,
            "canSubscribe", true,
            "canPublishData", true
        );

        SecretKey key = Keys.hmacShaKeyFor(properties.getApiSecret().getBytes(StandardCharsets.UTF_8));
        String token = Jwts.builder()
            .issuer(properties.getApiKey())
            .subject(identity)
            .issuedAt(Date.from(now))
            .notBefore(Date.from(now))
            .expiration(Date.from(exp))
            .claim("name", member.nickname())
            .claim("video", videoGrant)
            .signWith(key, Jwts.SIG.HS256)
            .compact();

        return new MediaTokenResponse(
            properties.getWsUrl(),
            session.getMediaRoomName(),
            identity,
            token,
            canPublish,
            true,
            properties.getTokenTtlSeconds()
        );
    }

    @Transactional
    public LiveIngress createIngress(Long actorId, Long sessionId) {
        LiveSession session = liveService.getSessionEntity(sessionId);
        LiveRoom room = liveService.getRoomEntity(session.getRoomId());
        if (!room.getHostId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "호스트만 RTMP 인입을 생성할 수 있습니다.");
        }
        return ingressRepository.findBySessionId(sessionId)
            .orElseGet(() -> {
                String providerIngressId = "IN_" + UuidManager.generateId().substring(0, 12);
                String ingressUrl = properties.getUrl().replace("http", "rtmp") + "/live";
                String streamKey = "sk_" + UuidManager.generateId();
                if (!properties.isIngressMock()) {
                    log.info("LiveKit Ingress creation requested for room={}", session.getMediaRoomName());
                }
                return ingressRepository.save(new LiveIngress(sessionId, providerIngressId, ingressUrl, streamKey));
            });
    }

    @Transactional
    public void deleteIngress(Long actorId, Long sessionId) {
        LiveSession session = liveService.getSessionEntity(sessionId);
        LiveRoom room = liveService.getRoomEntity(session.getRoomId());
        if (!room.getHostId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        LiveIngress ingress = ingressRepository.findBySessionId(sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "RTMP 인입 정보를 찾을 수 없습니다."));
        ingress.close();
    }

    @Transactional
    public LiveRecording startRecording(Long actorId, Long sessionId) {
        LiveSession session = liveService.getSessionEntity(sessionId);
        LiveRoom room = liveService.getRoomEntity(session.getRoomId());
        if (!room.getHostId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (session.getSessionStatus() != SessionStatus.LIVE) {
            throw new BusinessException(ErrorCode.LIVE_NOT_ACTIVE);
        }
        String egressId = "EG_" + UuidManager.generateId().substring(0, 12);
        String outputUrl = "s3://live2ver-recordings/" + session.getMediaRoomName() + ".mp4";
        LiveRecording recording = recordingRepository.save(new LiveRecording(sessionId, egressId, outputUrl));
        outboxService.enqueue("MEDIA", sessionId, "RECORDING_STARTED", Map.of(
            "sessionId", sessionId,
            "recordingUuid", recording.getRecordingUuid(),
            "outputUrl", outputUrl
        ));
        return recording;
    }

    @Transactional
    public LiveRecording stopRecording(Long actorId, Long sessionId) {
        LiveSession session = liveService.getSessionEntity(sessionId);
        LiveRoom room = liveService.getRoomEntity(session.getRoomId());
        if (!room.getHostId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        LiveRecording recording = recordingRepository
            .findTopBySessionIdAndRecordingStatusOrderByRecordingIdDesc(sessionId, "RECORDING")
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "진행 중인 녹화가 없습니다."));
        recording.stop(null);
        outboxService.enqueue("MEDIA", sessionId, "RECORDING_STOPPED", Map.of(
            "sessionId", sessionId,
            "recordingUuid", recording.getRecordingUuid(),
            "outputUrl", recording.getOutputUrl()
        ));
        return recording;
    }

    public void handleWebhook(String authHeader, Map<String, Object> eventPayload) {
        if (authHeader == null || authHeader.isBlank()) {
            throw new BusinessException(ErrorCode.INVALID_SIGNATURE, "LiveKit Webhook Authorization 헤더가 필요합니다.");
        }
        String event = String.valueOf(eventPayload.getOrDefault("event", "unknown"));
        log.info("Received LiveKit webhook event={}", event);
        outboxService.enqueue("MEDIA", "webhook", "LIVEKIT_" + event.toUpperCase(), Map.of(
            "event", event
        ));
    }
}
