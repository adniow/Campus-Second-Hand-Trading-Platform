package org.example.campussecondhandplatform.service;

import org.example.campussecondhandplatform.dto.AdminLoginDTO;
import org.example.campussecondhandplatform.entity.Admin;
import org.example.campussecondhandplatform.entity.User;
import org.example.campussecondhandplatform.exception.BusinessException;
import org.example.campussecondhandplatform.repository.AdminRepository;
import org.example.campussecondhandplatform.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.example.campussecondhandplatform.util.JwtUtil;
import org.example.campussecondhandplatform.service.RedisService;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisService redisService;

    /**
     * 管理员登录
     */
    public Map<String, Object> adminLogin(AdminLoginDTO loginDTO) {
        Admin admin = adminRepository.findByUsername(loginDTO.getUsername())
                .orElseThrow(() -> new BusinessException("用户名或密码错误"));

        if (admin.getStatus() == 0) {
            throw new BusinessException("账号已被禁用");
        }

        if (!passwordEncoder.matches(loginDTO.getPassword(), admin.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        String token = jwtUtil.generateAdminToken(admin.getId(), admin.getUsername());
        redisService.saveToken(token, admin.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("adminId", admin.getId());
        result.put("nickname", admin.getNickname());
        result.put("avatar", admin.getAvatar());

        return result;
    }

    /**
     * 获取待实名认证用户列表
     */
    public Page<User> getPendingVerificationUsers(Pageable pageable) {
        return userRepository.findByVerificationStatus(1, pageable);
    }

    /**
     * 审核用户实名认证
     */
    @Transactional
    public void verifyUser(Long userId, Integer result, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        if (user.getVerificationStatus() != 1) {
            throw new BusinessException("用户未提交认证申请");
        }

        if (result == 1) { // 通过
            user.setVerificationStatus(2);
        } else { // 拒绝
            user.setVerificationStatus(3);
            user.setVerificationRejectReason(reason);
        }

        userRepository.save(user);
        log.info("管理员审核了用户{}的实名认证，结果：{}", userId, result == 1 ? "通过" : "拒绝");
    }

    /**
     * 封禁用户
     */
    @Transactional
    public void banUser(Long userId, Integer days, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        user.setStatus(0);
        if (days != null && days > 0) {
            user.setBanEndTime(LocalDateTime.now().plusDays(days));
        }
        user.setViolationCount(user.getViolationCount() + 1);

        userRepository.save(user);

        // 清除用户Token
        redisService.clearPattern("token:*" + userId);

        log.info("管理员封禁了用户{}，时长：{}天", userId, days);
    }

    /**
     * 解封用户
     */
    @Transactional
    public void unbanUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));

        user.setStatus(1);
        user.setBanEndTime(null);

        userRepository.save(user);
        log.info("管理员解封了用户{}", userId);
    }

    /**
     * 获取所有用户（管理员用）
     */
    public Page<User> getAllUsers(String keyword, Integer status, Pageable pageable) {
        if (keyword != null && !keyword.isEmpty()) {
            if (status != null) {
                return userRepository.findByKeywordAndStatus(keyword, status, pageable);
            } else {
                return userRepository.findByKeyword(keyword, pageable);
            }
        } else {
            if (status != null) {
                return userRepository.findByStatus(status, pageable);
            } else {
                return userRepository.findAll(pageable);
            }
        }
    }

    /**
     * 获取系统统计数据
     */
    public Map<String, Object> getSystemStatistics() {
        Map<String, Object> stats = new HashMap<>();

        stats.put("totalUsers", userRepository.count());
        stats.put("activeUsers", userRepository.countByStatus(1));
        stats.put("bannedUsers", userRepository.countByStatus(0));
        stats.put("verifiedUsers", userRepository.countByVerificationStatus(2));
        stats.put("pendingVerificationUsers", userRepository.countByVerificationStatus(1));

        return stats;
    }

    /**
     * 清除所有缓存
     */
    public void clearAllCache() {
        redisService.clearAllCache();
        log.info("管理员清空了所有Redis缓存");
    }

    /**
     * 获取管理员信息
     */
    public Admin getAdminInfo(Long adminId) {
        return adminRepository.findById(adminId)
                .orElseThrow(() -> new BusinessException("管理员不存在"));
    }
}