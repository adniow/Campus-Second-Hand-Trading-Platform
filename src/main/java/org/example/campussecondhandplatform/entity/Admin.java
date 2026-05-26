package org.example.campussecondhandplatform.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "admins")
public class Admin {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", unique = true, nullable = false, length = 50)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "nickname", nullable = false, length = 50)
    private String nickname;

    @Column(name = "email", unique = true, nullable = false, length = 100)
    private String email;

    @Column(name = "avatar")
    private String avatar;

    @Column(name = "status", columnDefinition = "TINYINT DEFAULT 1")
    private Integer status = 1; // 0-禁用，1-正常

    @Column(name = "created_at", updatable = false, columnDefinition = "datetime")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at", columnDefinition = "datetime")
    private LocalDateTime updatedAt = LocalDateTime.now();
}