package com.live2ver.web.chat.controller;

import com.live2ver.web.chat.domain.LiveChat;
import com.live2ver.web.chat.domain.LiveChatBan;
import com.live2ver.web.chat.dto.ChatBanRequest;
import com.live2ver.web.chat.dto.CreateChatRequest;
import com.live2ver.web.chat.service.ChatService;
import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/live/rooms/{roomId}")
public class ChatController {
    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @GetMapping("/chats")
    public ApiResponse<List<LiveChat>> getRecentChats(
        @PathVariable Long roomId,
        @RequestParam(defaultValue = "50") int limit
    ) {
        return ApiResponse.ok(chatService.getRecentChats(roomId, limit));
    }

    @PostMapping("/chats")
    public ApiResponse<LiveChat> postChat(
        @PathVariable Long roomId,
        @Valid @RequestBody CreateChatRequest request
    ) {
        return ApiResponse.ok(chatService.saveChat(SecurityUtils.getCurrentMemberId(), roomId, request));
    }

    @DeleteMapping("/chats/{chatId}")
    public ApiResponse<Void> deleteChat(@PathVariable Long roomId, @PathVariable Long chatId) {
        chatService.deleteChat(SecurityUtils.getCurrentMemberId(), roomId, chatId, SecurityUtils.isAdmin());
        return ApiResponse.okMessage("채팅이 삭제되었습니다.");
    }

    @PostMapping("/chat-bans")
    public ApiResponse<LiveChatBan> banMember(
        @PathVariable Long roomId,
        @Valid @RequestBody ChatBanRequest request
    ) {
        return ApiResponse.ok("채팅이 금지되었습니다.",
            chatService.banMember(SecurityUtils.getCurrentMemberId(), roomId, request, SecurityUtils.isAdmin()));
    }

    @DeleteMapping("/chat-bans/{memberId}")
    public ApiResponse<Void> unbanMember(@PathVariable Long roomId, @PathVariable Long memberId) {
        chatService.unbanMember(SecurityUtils.getCurrentMemberId(), roomId, memberId, SecurityUtils.isAdmin());
        return ApiResponse.okMessage("채팅 금지가 해제되었습니다.");
    }
}
