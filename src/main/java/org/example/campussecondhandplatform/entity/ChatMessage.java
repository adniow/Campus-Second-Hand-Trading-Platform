package org.example.campussecondhandplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "chat_messages")
public class ChatMessage extends BaseEntity {

    @Column(name = "session_id", length = 100)
    private String sessionId;

    @Column(name = "sender_id", nullable = false)
    private Long senderId;

    @Column(name = "receiver_id", nullable = false)
    private Long receiverId;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "message_type")
    private Integer messageType = 1;  // 1-文字,2-图片,3-系统消息

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_read")
    private Integer isRead = 0;

    @Column(name = "read_time")
    private LocalDateTime readTime;
}