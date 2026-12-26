package com.live2ver.web.live.service;

import com.live2ver.web.common.config.RedisStateService;
import com.live2ver.web.common.event.OutboxService;
import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.live.domain.*;
import com.live2ver.web.live.dto.*;
import com.live2ver.web.live.enums.GuestStatus;
import com.live2ver.web.live.enums.RoomStatus;
import com.live2ver.web.live.enums.SessionStatus;
import com.live2ver.web.live.repository.*;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class LiveService {
    private final LiveRoomRepository roomRepository;
    private final LiveSessionRepository sessionRepository;
    private final LiveGuestRepository guestRepository;
    private final LiveModeratorRepository moderatorRepository;
    private final LiveCategoryRepository categoryRepository;
    private final RedisStateService redisStateService;
    private final OutboxService outboxService;

    public LiveService(
        LiveRoomRepository roomRepository,
        LiveSessionRepository sessionRepository,
        LiveGuestRepository guestRepository,
        LiveModeratorRepository moderatorRepository,
        LiveCategoryRepository categoryRepository,
        RedisStateService redisStateService,
        OutboxService outboxService
    ) {
        this.roomRepository = roomRepository;
        this.sessionRepository = sessionRepository;
        this.guestRepository = guestRepository;
        this.moderatorRepository = moderatorRepository;
        this.categoryRepository = categoryRepository;
        this.redisStateService = redisStateService;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    public List<LiveCategory> getCategories() {
        return categoryRepository.findByActiveTrueOrderBySortOrderAsc();
    }

    @Transactional
    public LiveRoomResponse createRoom(Long hostId, CreateLiveRoomRequest request) {
        LiveRoom room = roomRepository.save(new LiveRoom(
            hostId,
            request.title(),
            request.description(),
            request.categoryId(),
            request.thumbnailUrl(),
            request.visibility(),
            request.maxGuestCount() == null ? 4 : request.maxGuestCount()
        ));
        return toResponse(room);
    }

    @Transactional
    public LiveRoomResponse updateRoom(Long actorId, Long roomId, UpdateLiveRoomRequest request) {
        LiveRoom room = getRoomEntity(roomId);
        assertHost(room, actorId);
        room.updateInfo(request.title(), request.description(), request.categoryId(),
            request.thumbnailUrl(), request.visibility());
        return toResponse(room);
    }

    @Transactional
    public LiveRoomResponse startLive(Long actorId, Long roomId) {
        LiveRoom room = getRoomEntity(roomId);
        assertHost(room, actorId);
        if (room.getRoomStatus() == RoomStatus.LIVE) {
            throw new BusinessException(ErrorCode.INVALID_STATE_TRANSITION, "이미 방송 중입니다.");
        }
        if (room.getRoomStatus() == RoomStatus.LOCKED) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "잠금 상태의 방송방입니다.");
        }
        room.markLive();
        LiveSession session = sessionRepository.save(new LiveSession(roomId));
        outboxService.enqueue("LIVE", roomId, "LIVE_STARTED", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "hostId", room.getHostId(),
            "mediaRoomName", session.getMediaRoomName(),
            "title", room.getTitle()
        ));
        return LiveRoomResponse.from(room, session, redisStateService.getViewerCount(roomId));
    }

    @Transactional
    public LiveRoomResponse endLive(Long actorId, Long roomId, boolean isAdmin) {
        LiveRoom room = getRoomEntity(roomId);
        if (!isAdmin) assertHost(room, actorId);
        LiveSession session = sessionRepository
            .findTopByRoomIdAndSessionStatusOrderBySessionIdDesc(roomId, SessionStatus.LIVE)
            .orElse(null);
        room.markEnded();
        if (session != null) {
            session.end();
        }
        redisStateService.clearViewerCount(roomId);
        outboxService.enqueue("LIVE", roomId, "LIVE_ENDED", Map.of(
            "roomId", roomId,
            "sessionId", session == null ? 0L : session.getSessionId(),
            "hostId", room.getHostId()
        ));
        return LiveRoomResponse.from(room, session, 0L);
    }

    @Transactional(readOnly = true)
    public LiveRoomResponse getRoom(Long roomId) {
        return toResponse(getRoomEntity(roomId));
    }

    @Transactional(readOnly = true)
    public List<LiveRoomResponse> listRooms(String status, Long categoryId) {
        List<LiveRoom> rooms;
        if (status != null && !status.isBlank()) {
            RoomStatus roomStatus = RoomStatus.valueOf(status.toUpperCase());
            rooms = categoryId != null
                ? roomRepository.findByRoomStatusAndCategoryIdOrderByUpdatedAtDesc(roomStatus, categoryId)
                : roomRepository.findByRoomStatusOrderByUpdatedAtDesc(roomStatus);
        } else {
            rooms = roomRepository.findAllByOrderByCreatedAtDesc();
        }
        return rooms.stream().map(this::toResponse).toList();
    }

    @Transactional
    public Map<String, Object> joinRoom(Long memberId, Long roomId) {
        LiveRoom room = getRoomEntity(roomId);
        LiveSession session = getActiveSessionOrThrow(roomId);
        long viewers = redisStateService.incrementViewer(roomId);
        session.updatePeakViewer(viewers);
        outboxService.enqueue("LIVE", roomId, "USER_JOINED", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "memberId", memberId,
            "viewerCount", viewers
        ));
        return Map.of(
            "roomId", room.getRoomId(),
            "sessionId", session.getSessionId(),
            "mediaRoomName", session.getMediaRoomName(),
            "viewerCount", viewers
        );
    }

    @Transactional
    public Map<String, Object> leaveRoom(Long memberId, Long roomId) {
        getRoomEntity(roomId);
        long viewers = redisStateService.decrementViewer(roomId);
        outboxService.enqueue("LIVE", roomId, "USER_LEFT", Map.of(
            "roomId", roomId,
            "memberId", memberId,
            "viewerCount", viewers
        ));
        return Map.of("roomId", roomId, "viewerCount", viewers);
    }

    @Transactional
    public LiveGuest inviteGuest(Long hostId, Long roomId, InviteGuestRequest request) {
        LiveRoom room = getRoomEntity(roomId);
        assertHost(room, hostId);
        LiveSession session = getActiveSessionOrThrow(roomId);
        int seatNo = request.seatNo() != null ? request.seatNo() : findAvailableSeat(session.getSessionId(), room.getMaxGuestCount());
        if (seatNo < 1 || seatNo > room.getMaxGuestCount()) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "유효하지 않은 게스트 좌석 번호입니다.");
        }
        if (guestRepository.existsBySessionIdAndSeatNo(session.getSessionId(), seatNo)) {
            throw new BusinessException(ErrorCode.CONFLICT, "이미 사용 중인 좌석입니다.");
        }
        LiveGuest guest = guestRepository.save(new LiveGuest(session.getSessionId(), request.memberId(), seatNo));
        outboxService.enqueue("LIVE", roomId, "GUEST_INVITED", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "memberId", request.memberId(),
            "seatNo", seatNo
        ));
        return guest;
    }

    @Transactional
    public LiveGuest acceptGuest(Long actorId, Long roomId, Long memberId) {
        if (!actorId.equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "본인의 초대만 수락할 수 있습니다.");
        }
        LiveSession session = getActiveSessionOrThrow(roomId);
        LiveGuest guest = guestRepository.findBySessionIdAndMemberId(session.getSessionId(), memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "초대 내역을 찾을 수 없습니다."));
        guest.accept();
        outboxService.enqueue("LIVE", roomId, "GUEST_JOINED", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "memberId", memberId,
            "seatNo", guest.getSeatNo()
        ));
        return guest;
    }

    @Transactional
    public LiveGuest rejectGuest(Long actorId, Long roomId, Long memberId) {
        if (!actorId.equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "본인의 초대만 거절할 수 있습니다.");
        }
        LiveSession session = getActiveSessionOrThrow(roomId);
        LiveGuest guest = guestRepository.findBySessionIdAndMemberId(session.getSessionId(), memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "초대 내역을 찾을 수 없습니다."));
        guest.reject();
        outboxService.enqueue("LIVE", roomId, "GUEST_REJECTED", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "memberId", memberId
        ));
        return guest;
    }

    @Transactional
    public void removeGuest(Long actorId, Long roomId, Long memberId) {
        LiveRoom room = getRoomEntity(roomId);
        if (!room.getHostId().equals(actorId) && !actorId.equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        LiveSession session = getActiveSessionOrThrow(roomId);
        LiveGuest guest = guestRepository.findBySessionIdAndMemberId(session.getSessionId(), memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게스트 정보를 찾을 수 없습니다."));
        guest.leave();
        outboxService.enqueue("LIVE", roomId, "GUEST_LEFT", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "memberId", memberId
        ));
    }

    @Transactional
    public void addModerator(Long hostId, Long roomId, Long targetMemberId) {
        LiveRoom room = getRoomEntity(roomId);
        assertHost(room, hostId);
        LiveSession session = getActiveSessionOrThrow(roomId);
        if (!moderatorRepository.existsBySessionIdAndMemberId(session.getSessionId(), targetMemberId)) {
            moderatorRepository.save(new LiveModerator(session.getSessionId(), targetMemberId));
        }
    }

    @Transactional
    public void removeModerator(Long hostId, Long roomId, Long targetMemberId) {
        LiveRoom room = getRoomEntity(roomId);
        assertHost(room, hostId);
        LiveSession session = getActiveSessionOrThrow(roomId);
        moderatorRepository.deleteById(new LiveModerator.LiveModeratorId(session.getSessionId(), targetMemberId));
    }

    @Transactional(readOnly = true)
    public LiveRoom getRoomEntity(Long roomId) {
        return roomRepository.findById(roomId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "방송방을 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public LiveSession getSessionEntity(Long sessionId) {
        return sessionRepository.findById(sessionId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "방송 세션을 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public LiveSession getActiveSessionOrThrow(Long roomId) {
        return sessionRepository.findTopByRoomIdAndSessionStatusOrderBySessionIdDesc(roomId, SessionStatus.LIVE)
            .orElseThrow(() -> new BusinessException(ErrorCode.LIVE_NOT_ACTIVE));
    }

    @Transactional(readOnly = true)
    public boolean canPublish(Long sessionId, Long memberId) {
        LiveSession session = getSessionEntity(sessionId);
        LiveRoom room = getRoomEntity(session.getRoomId());
        if (room.getHostId().equals(memberId)) return true;
        return guestRepository.existsBySessionIdAndMemberIdAndGuestStatus(sessionId, memberId, GuestStatus.JOINED);
    }

    @Transactional(readOnly = true)
    public boolean isHostOrModerator(Long roomId, Long memberId) {
        LiveRoom room = getRoomEntity(roomId);
        if (room.getHostId().equals(memberId)) return true;
        return sessionRepository.findTopByRoomIdAndSessionStatusOrderBySessionIdDesc(roomId, SessionStatus.LIVE)
            .map(s -> moderatorRepository.existsBySessionIdAndMemberId(s.getSessionId(), memberId))
            .orElse(false);
    }

    private LiveRoomResponse toResponse(LiveRoom room) {
        LiveSession session = sessionRepository.findTopByRoomIdAndSessionStatusOrderBySessionIdDesc(
            room.getRoomId(), SessionStatus.LIVE).orElse(null);
        return LiveRoomResponse.from(room, session, redisStateService.getViewerCount(room.getRoomId()));
    }

    private void assertHost(LiveRoom room, Long actorId) {
        if (!room.getHostId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "호스트만 수행할 수 있는 작업입니다.");
        }
    }

    private int findAvailableSeat(Long sessionId, int maxSeats) {
        for (int i = 1; i <= maxSeats; i++) {
            if (!guestRepository.existsBySessionIdAndSeatNo(sessionId, i)) {
                return i;
            }
        }
        throw new BusinessException(ErrorCode.CONFLICT, "사용 가능한 게스트 좌석이 없습니다.");
    }
}
