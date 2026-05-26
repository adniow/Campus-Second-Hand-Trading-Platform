package org.example.campussecondhandplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "product", indexes = {
        @Index(name = "idx_user_id", columnList = "user_id"),
        @Index(name = "idx_category_id", columnList = "category_id"),
        @Index(name = "idx_status", columnList = "status")
})
public class Product extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "category_id", nullable = false)
    private Integer categoryId;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "original_price", precision = 10, scale = 2)
    private BigDecimal originalPrice;

    @Column(columnDefinition = "JSON")
    private String images;  // JSON数组格式存储图片URL

    @Column(name = "`condition`")
    private Integer condition = 1;  // 1-全新,2-几乎全新,3-有使用痕迹,4-有明显瑕疵

    @Column(name = "trade_type")
    private Integer tradeType = 1;  // 1-仅自提,2-仅邮寄,3-两者均可

    private Integer status = 0;  // 0-待审核,1-已上架,2-已下架,3-已售出,4-审核未通过

    @Column(name = "audit_reason", length = 255)
    private String auditReason;

    @Column(name = "view_count")
    private Integer viewCount = 0;

    @Column(name = "favorite_count")
    private Integer favoriteCount = 0;

    @Column(name = "is_hot")
    private Integer isHot = 0;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Transient
    private Boolean favorited = false;
}