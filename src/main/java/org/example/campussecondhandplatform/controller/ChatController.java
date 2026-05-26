package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.dto.ChatMessageDTO;
import org.example.campussecondhandplatform.entity.ChatMessage;
import org.example.campussecondhandplatform.service.ChatService;
import org.example.campussecondhandplatform.util.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    /**
     * 发送消息
     */
    @PostMapping("/message")
    public Result<?> sendMessage(@Valid @RequestBody ChatMessageDTO messageDTO,
                                @RequestAttribute Long userId) {
        ChatMessage message = chatService.sendMessage(messageDTO, userId);
        return Result.success(message);
    }

    /**
     * 获取聊天记录
     */
    @GetMapping("/messages/{sessionId}")
    public Result<?> getChatMessages(@PathVariable String sessionId,
                                    @RequestParam(defaultValue = "0") int page,
                                    @RequestParam(defaultValue = "50") int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<ChatMessage> messages = chatService.getChatMessages(sessionId, pageable);
        return Result.success(messages);
    }

    /**
     * 获取用户会话列表
     */
    @GetMapping("/conversations")
    public Result<?> getUserConversations(@RequestAttribute Long userId) {
        List<Map<String, Object>> conversations = chatService.getUserConversations(userId);
        return Result.success(conversations);
    }

    /**
     * 标记消息为已读
     */
    @PostMapping("/messages/{sessionId}/read")
    public Result<?> markMessagesAsRead(@PathVariable String sessionId,
                                       @RequestAttribute Long userId) {
        chatService.markMessagesAsRead(sessionId, userId);
        return Result.success("消息已标记为已读");
    }

    /**
     * 获取未读消息数
     */
    @GetMapping("/unread-count")
    public Result<?> getUnreadCount(@RequestAttribute Long userId) {
        Long unreadCount = chatService.getUnreadCount(userId);
        return Result.success(Map.of("unreadCount", unreadCount));
    }

    /**
     * 创建或获取会话
     */
    @GetMapping("/session/{otherUserId}")
    public Result<?> getOrCreateSession(@PathVariable Long otherUserId,
                                       @RequestAttribute Long userId,
                                       @RequestParam(required = false) Long productId) {
        String sessionId = chatService.getOrCreateSession(userId, otherUserId, productId);
        return Result.success(Map.of("sessionId", sessionId));
    }

    /**
     * 删除会话
     */
    @DeleteMapping("/conversation/{sessionId}")
    public Result<?> deleteConversation(@PathVariable String sessionId,
                                       @RequestAttribute Long userId) {
        chatService.deleteConversation(sessionId, userId);
        return Result.success("会话已删除");
    }

    /**
     * 获取聊天统计信息
     */
    @GetMapping("/stats")
    public Result<?> getConversationStats(@RequestAttribute Long userId) {
        Map<String, Object> stats = chatService.getConversationStats(userId);
        return Result.success(stats);
    }
}