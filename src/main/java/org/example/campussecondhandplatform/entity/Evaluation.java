package org.example.campussecondhandplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "evaluations")
public class Evaluation extends BaseEntity {

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Column(name = "product_id", nullable = false)
    private Long productId;

    @Column(name = "buyer_id", nullable = false)
    private Long buyerId;

    @Column(name = "seller_id", nullable = false)
    private Long sellerId;

    @Column(name = "is_anonymous")
    private Boolean isAnonymous = false;

    @Column(nullable = false)
    private Integer rating; // 1-5星

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(columnDefinition = "TEXT")
    private String images;  // 改为 TEXT，MySQL 5.5 不支持 JSON

    @Column(columnDefinition = "TEXT")
    private String reply;

    @Column(name = "reply_time")
    private LocalDateTime replyTime;
}