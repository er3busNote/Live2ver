package com.live2ver.web.chat.repository;

import com.live2ver.web.chat.domain.LiveChat;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveChatRepository extends JpaRepository<LiveChat, Long> {
    List<LiveChat> findBySessionIdAndMessageStatusOrderByChatIdDesc(Long sessionId, String status, Pageable pageable);
    Optional<LiveChat> findByMessageUuid(String messageUuid);
}
