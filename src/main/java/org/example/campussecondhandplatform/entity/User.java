package org.example.campussecondhandplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Entity
@Table(name = "user", indexes = {
        @Index(name = "idx_student_id", columnList = "student_id"),
        @Index(name = "idx_email", columnList = "email"),
        @Index(name = "idx_status", columnList = "status")
})
public class User extends BaseEntity {

    @Column(name = "student_id", unique = true, nullable = false, length = 20)
    private String studentId;

    @Column(unique = true, nullable = false, length = 100)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(length = 50)
    private String nickname;

    @Column(length = 500)
    private String avatar;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "real_name", length = 50)
    private String realName;

    @Column(name = "id_card", length = 18)
    private String idCard;

    @Column(name = "student_card_url", length = 500)
    private String studentCardUrl;

    @Column(name = "verification_status")
    private Integer verificationStatus = 0;  // 0-未认证，1-待审核，2-已通过，3-已拒绝

    @Column(name = "verification_reject_reason", length = 255)
    private String verificationRejectReason;

    private Integer role = 0;  // 0-普通用户,1-管理员

    private Integer status = 1;  // 0-封禁,1-正常

    @Column(name = "violation_count")
    private Integer violationCount = 0;

    @Column(name = "ban_end_time")
    private LocalDateTime banEndTime;

    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    @Column(name = "last_login_ip")
    private String lastLoginIp;
}