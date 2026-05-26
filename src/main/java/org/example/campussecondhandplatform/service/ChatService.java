package org.example.campussecondhandplatform.service;

import org.example.campussecondhandplatform.dto.ChatMessageDTO;
import org.example.campussecondhandplatform.entity.ChatMessage;
import org.example.campussecondhandplatform.exception.BusinessException;
import org.example.campussecondhandplatform.repository.ChatMessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final RedisService redisService;

    /**
     * 发送消息
     */
    @Transactional
    public ChatMessage sendMessage(ChatMessageDTO messageDTO, Long senderId) {
        // 生成会话ID
        String sessionId = generateSessionId(messageDTO.getReceiverId(), senderId, messageDTO.getProductId());

        ChatMessage message = new ChatMessage();
        message.setSessionId(sessionId);
        message.setSenderId(senderId);
        message.setReceiverId(messageDTO.getReceiverId());
        message.setProductId(messageDTO.getProductId());
        message.setMessageType(messageDTO.getMessageType() != null ? messageDTO.getMessageType() : 1);
        message.setContent(messageDTO.getContent());
        message.setIsRead(0);

        ChatMessage savedMessage = chatMessageRepository.save(message);

        // 缓存会话信息到Redis
        Map<String, Object> sessionInfo = new HashMap<>();
        sessionInfo.put("sessionId", sessionId);
        sessionInfo.put("senderId", senderId);
        sessionInfo.put("receiverId", messageDTO.getReceiverId());
        sessionInfo.put("productId", messageDTO.getProductId());
        sessionInfo.put("lastMessage", messageDTO.getContent());
        sessionInfo.put("lastMessageTime", LocalDateTime.now());
        sessionInfo.put("unreadCount", getUnreadCount(messageDTO.getReceiverId(), senderId));

        redisService.cacheChatSession(sessionId, sessionInfo);

        log.info("用户{}发送消息给用户{}, 会话ID: {}", senderId, messageDTO.getReceiverId(), sessionId);
        return savedMessage;
    }

    /**
     * 获取聊天记录
     */
    public Page<ChatMessage> getChatMessages(String sessionId, Pageable pageable) {
        return chatMessageRepository.findBySessionIdOrderByCreatedAtAsc(sessionId, pageable);
    }

    /**
     * 获取用户的会话列表
     */
    public List<Map<String, Object>> getUserConversations(Long userId) {
        // 获取用户参与的所有会话的最后一条消息
        List<Object[]> conversations = chatMessageRepository.findUserConversations(userId);

        return conversations.stream().map(conversation -> {
            Map<String, Object> convMap = new HashMap<>();
            convMap.put("sessionId", conversation[0]);
            convMap.put("otherUserId", conversation[1]);
            convMap.put("productId", conversation[2]);
            convMap.put("lastMessage", conversation[3]);
            convMap.put("lastMessageTime", conversation[4]);
            convMap.put("unreadCount", conversation[5]);
            return convMap;
        }).collect(Collectors.toList());
    }

    /**
     * 标记消息为已读
     */
    @Transactional
    public void markMessagesAsRead(String sessionId, Long userId) {
        chatMessageRepository.markMessagesAsRead(sessionId, userId);

        // 更新Redis中的未读消息数
        Map<String, Object> sessionInfo = redisService.getChatSession(sessionId);
        if (sessionInfo != null) {
            sessionInfo.put("unreadCount", 0);
            redisService.cacheChatSession(sessionId, sessionInfo);
        }
    }

    /**
     * 获取未读消息数
     */
    public Long getUnreadCount(Long userId) {
        return chatMessageRepository.countByReceiverIdAndIsRead(userId, 0);
    }

    /**
     * 获取与特定用户的未读消息数
     */
    public Long getUnreadCount(Long receiverId, Long senderId) {
        String sessionId = generateSessionId(receiverId, senderId, null);
        return chatMessageRepository.countBySessionIdAndReceiverIdAndIsRead(sessionId, receiverId, 0);
    }

    /**
     * 生成会话ID
     */
    private String generateSessionId(Long userId1, Long userId2, Long productId) {
        Long smallerId = Math.min(userId1, userId2);
        Long largerId = Math.max(userId1, userId2);

        if (productId != null) {
            return String.format("chat_%d_%d_%d", smallerId, largerId, productId);
        } else {
            return String.format("chat_%d_%d", smallerId, largerId);
        }
    }

    /**
     * 创建或获取会话
     */
    public String getOrCreateSession(Long userId1, Long userId2, Long productId) {
        String sessionId = generateSessionId(userId1, userId2, productId);

        // 检查会话是否存在
        if (redisService.getChatSession(sessionId) == null) {
            // 创建新的会话信息
            Map<String, Object> sessionInfo = new HashMap<>();
            sessionInfo.put("sessionId", sessionId);
            sessionInfo.put("user1", userId1);
            sessionInfo.put("user2", userId2);
            sessionInfo.put("productId", productId);
            sessionInfo.put("createdAt", LocalDateTime.now());
            sessionInfo.put("lastMessage", "");
            sessionInfo.put("lastMessageTime", LocalDateTime.now());
            sessionInfo.put("unreadCount", 0L);

            redisService.cacheChatSession(sessionId, sessionInfo);
        }

        return sessionId;
    }

    /**
     * 删除会话
     */
    @Transactional
    public void deleteConversation(String sessionId, Long userId) {
        // 检查用户是否有权限删除此会话
        List<ChatMessage> messages = chatMessageRepository.findBySessionId(sessionId);
        boolean hasPermission = messages.stream()
                .anyMatch(msg -> msg.getSenderId().equals(userId) || msg.getReceiverId().equals(userId));

        if (!hasPermission) {
            throw new BusinessException("无权删除此会话");
        }

        // 删除会话消息
        chatMessageRepository.deleteBySessionId(sessionId);

        // 删除Redis中的会话信息
        redisService.delete(redisService.CHAT_SESSION_PREFIX + sessionId);

        log.info("用户{}删除了会话{}", userId, sessionId);
    }

    /**
     * 获取会话统计信息
     */
    public Map<String, Object> getConversationStats(Long userId) {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalConversations", chatMessageRepository.countDistinctSessionsByUserId(userId));
        stats.put("unreadMessages", getUnreadCount(userId));
        stats.put("activeConversations", chatMessageRepository.countActiveConversationsByUserId(userId));

        return stats;
    }
}