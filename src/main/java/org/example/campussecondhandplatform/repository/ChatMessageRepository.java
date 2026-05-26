package org.example.campussecondhandplatform.repository;

import org.example.campussecondhandplatform.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    Page<ChatMessage> findBySessionIdOrderByCreatedAtAsc(String sessionId, Pageable pageable);

    List<ChatMessage> findBySessionId(String sessionId);

    Long countByReceiverIdAndIsRead(Long receiverId, Integer isRead);

    Long countBySessionIdAndReceiverIdAndIsRead(String sessionId, Long receiverId, Integer isRead);

    @Query("SELECT DISTINCT cm.sessionId FROM ChatMessage cm WHERE cm.senderId = :userId OR cm.receiverId = :userId")
    List<String> findDistinctSessionsByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE ChatMessage cm SET cm.isRead = 1 WHERE cm.sessionId = :sessionId AND cm.receiverId = :receiverId")
    void markMessagesAsRead(@Param("sessionId") String sessionId, @Param("receiverId") Long receiverId);

    @Modifying
    @Query("DELETE FROM ChatMessage cm WHERE cm.sessionId = :sessionId")
    void deleteBySessionId(@Param("sessionId") String sessionId);

    @Query("SELECT cm.sessionId, " +
           "CASE WHEN cm.senderId = :userId THEN cm.receiverId ELSE cm.senderId END as otherUserId, " +
           "cm.productId, cm.content as lastMessage, cm.createdAt as lastMessageTime, " +
            "(SELECT COUNT(cm2) FROM ChatMessage cm2 WHERE cm2.sessionId = cm.sessionId AND cm2.receiverId = :userId AND cm2.isRead = 0) as unreadCount " +
           "FROM ChatMessage cm " +
           "WHERE (cm.senderId = :userId OR cm.receiverId = :userId) " +
           "AND cm.createdAt = (SELECT MAX(cm3.createdAt) FROM ChatMessage cm3 WHERE cm3.sessionId = cm.sessionId) " +
           "ORDER BY cm.createdAt DESC")
    List<Object[]> findUserConversations(@Param("userId") Long userId);

    @Query("SELECT COUNT(DISTINCT cm.sessionId) FROM ChatMessage cm WHERE cm.senderId = :userId OR cm.receiverId = :userId")
    Long countDistinctSessionsByUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(DISTINCT cm.sessionId) FROM ChatMessage cm WHERE (cm.senderId = :userId OR cm.receiverId = :userId) AND cm.createdAt >= CURRENT_DATE - 7")
    Long countActiveConversationsByUserId(@Param("userId") Long userId);
}