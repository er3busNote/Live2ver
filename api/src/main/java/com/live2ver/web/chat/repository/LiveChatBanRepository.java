package com.live2ver.web.chat.repository;

import com.live2ver.web.chat.domain.LiveChatBan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveChatBanRepository extends JpaRepository<LiveChatBan, LiveChatBan.LiveChatBanId> {}
