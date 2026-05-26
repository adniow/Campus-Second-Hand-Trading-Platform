package org.example.campussecondhandplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "reports")
public class Report extends BaseEntity {

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "target_type", nullable = false)
    private Integer targetType;  // 1-商品,2-用户

    @Column(name = "target_id", nullable = false)
    private Long targetId;

    @Column(nullable = false, length = 255)
    private String reason;

    @Column(length = 1000)
    private String description;

    @Column(columnDefinition = "JSON")
    private String images;

    private Integer status = 0;  // 0-待处理,1-已处理,2-已驳回

    @Column(name = "handle_result", length = 255)
    private String handleResult;

    @Column(name = "handler_id")
    private Long handlerId;

    @Column(name = "handled_at")
    private LocalDateTime handledAt;
}
