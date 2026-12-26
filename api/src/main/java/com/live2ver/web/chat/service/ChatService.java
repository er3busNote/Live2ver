package com.live2ver.web.chat.service;

import com.live2ver.web.chat.domain.LiveChat;
import com.live2ver.web.chat.domain.LiveChatBan;
import com.live2ver.web.chat.dto.ChatBanRequest;
import com.live2ver.web.chat.dto.CreateChatRequest;
import com.live2ver.web.chat.repository.LiveChatBanRepository;
import com.live2ver.web.chat.repository.LiveChatRepository;
import com.live2ver.web.common.event.OutboxService;
import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.live.domain.LiveSession;
import com.live2ver.web.live.service.LiveService;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {
    private final LiveChatRepository chatRepository;
    private final LiveChatBanRepository banRepository;
    private final LiveService liveService;
    private final OutboxService outboxService;

    public ChatService(
        LiveChatRepository chatRepository,
        LiveChatBanRepository banRepository,
        LiveService liveService,
        OutboxService outboxService
    ) {
        this.chatRepository = chatRepository;
        this.banRepository = banRepository;
        this.liveService = liveService;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    public List<LiveChat> getRecentChats(Long roomId, int limit) {
        LiveSession session = liveService.getActiveSessionOrThrow(roomId);
        int bounded = Math.max(1, Math.min(limit, 200));
        return chatRepository.findBySessionIdAndMessageStatusOrderByChatIdDesc(
            session.getSessionId(), "NORMAL", PageRequest.of(0, bounded));
    }

    @Transactional
    public LiveChat saveChat(Long memberId, Long roomId, CreateChatRequest request) {
        LiveSession session = liveService.getActiveSessionOrThrow(roomId);
        boolean banned = banRepository.findById(new LiveChatBan.LiveChatBanId(session.getSessionId(), memberId))
            .map(LiveChatBan::isActive)
            .orElse(false);
        if (banned) {
            throw new BusinessException(ErrorCode.CHAT_BANNED);
        }
        if (request.clientMessageId() != null && !request.clientMessageId().isBlank()) {
            var existing = chatRepository.findByMessageUuid(request.clientMessageId());
            if (existing.isPresent()) {
                return existing.get();
            }
        }
        LiveChat chat = chatRepository.save(new LiveChat(
            request.clientMessageId(), session.getSessionId(), memberId, request.messageType(), request.content()));
        outboxService.enqueue("CHAT", roomId, "CHAT_MESSAGE", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "chatId", chat.getChatId(),
            "messageUuid", chat.getMessageUuid(),
            "memberId", memberId,
            "content", chat.getMessageContent()
        ));
        return chat;
    }

    @Transactional
    public void deleteChat(Long actorId, Long roomId, Long chatId, boolean isAdmin) {
        if (!isAdmin && !liveService.isHostOrModerator(roomId, actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        LiveChat chat = chatRepository.findById(chatId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "채팅 메시지를 찾을 수 없습니다."));
        chat.delete();
        outboxService.enqueue("CHAT", roomId, "CHAT_DELETE", Map.of(
            "roomId", roomId,
            "chatId", chatId,
            "messageUuid", chat.getMessageUuid()
        ));
    }

    @Transactional
    public LiveChatBan banMember(Long actorId, Long roomId, ChatBanRequest request, boolean isAdmin) {
        if (!isAdmin && !liveService.isHostOrModerator(roomId, actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        LiveSession session = liveService.getActiveSessionOrThrow(roomId);
        Instant expireAt = request.durationMinutes() == null
            ? null
            : Instant.now().plus(request.durationMinutes(), ChronoUnit.MINUTES);
        LiveChatBan ban = banRepository.save(
            new LiveChatBan(session.getSessionId(), request.memberId(), request.reason(), expireAt));
        outboxService.enqueue("CHAT", roomId, "CHAT_BANNED", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "memberId", request.memberId(),
            "reason", request.reason() == null ? "" : request.reason()
        ));
        return ban;
    }

    @Transactional
    public void unbanMember(Long actorId, Long roomId, Long targetMemberId, boolean isAdmin) {
        if (!isAdmin && !liveService.isHostOrModerator(roomId, actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        LiveSession session = liveService.getActiveSessionOrThrow(roomId);
        banRepository.deleteById(new LiveChatBan.LiveChatBanId(session.getSessionId(), targetMemberId));
        outboxService.enqueue("CHAT", roomId, "CHAT_UNBANNED", Map.of(
            "roomId", roomId,
            "sessionId", session.getSessionId(),
            "memberId", targetMemberId
        ));
    }
}
