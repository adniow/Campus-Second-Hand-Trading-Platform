package org.example.campussecondhandplatform.service;

import org.example.campussecondhandplatform.dto.LoginDTO;
import org.example.campussecondhandplatform.dto.RegisterDTO;
import org.example.campussecondhandplatform.entity.User;
import org.example.campussecondhandplatform.exception.BusinessException;
import org.example.campussecondhandplatform.repository.UserRepository;
import org.example.campussecondhandplatform.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RedisService redisService;

    /**
     * 用户注册
     */
    @Transactional
    public Map<String, Object> register(RegisterDTO registerDTO) {
        // 检查密码和确认密码是否一致
        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            throw new BusinessException("两次输入的密码不一致");
        }

        // 检查学号是否已存在
        if (userRepository.existsByStudentId(registerDTO.getStudentId())) {
            throw new BusinessException("学号已注册");
        }

        // 创建新用户
        User user = new User();
        user.setStudentId(registerDTO.getStudentId());
        user.setEmail(registerDTO.getStudentId() + "@campus.edu");
        user.setPassword(passwordEncoder.encode(registerDTO.getPassword()));
        user.setNickname(registerDTO.getNickname() != null && !registerDTO.getNickname().isEmpty()
                ? registerDTO.getNickname() : "用户" + registerDTO.getStudentId());
        user.setVerificationStatus(0);
        user.setRole(0);
        user.setStatus(1);
        user.setViolationCount(0);

        userRepository.save(user);

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getStudentId(), user.getRole());
        redisService.set("user:token:" + user.getId(), token, 24, TimeUnit.HOURS);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());
        result.put("verificationStatus", user.getVerificationStatus());

        return result;
    }

    /**
     * 用户登录
     */
    public Map<String, Object> login(LoginDTO loginDTO) {
        User user = userRepository.findByStudentIdOrEmail(loginDTO.getAccount())
                .orElseThrow(() -> new BusinessException("账号或密码错误"));

        // 检查账号状态
        if (user.getStatus() == 0) {
            throw new BusinessException("账号已被封禁");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException("账号或密码错误");
        }

        // 更新最后登录时间
        user.setLastLoginTime(LocalDateTime.now());
        userRepository.save(user);

        // 生成Token
        String token = jwtUtil.generateToken(user.getId(), user.getStudentId(), user.getRole());
        redisService.set("user:token:" + user.getId(), token, 24, TimeUnit.HOURS);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userId", user.getId());
        result.put("nickname", user.getNickname());
        result.put("avatar", user.getAvatar());
        result.put("role", user.getRole());
        result.put("verificationStatus", user.getVerificationStatus());

        return result;
    }

    /**
     * 用户登出
     */
    @Transactional
    public void logout(Long userId) {
        redisService.delete("user:token:" + userId);
        log.info("用户{}已登出", userId);
    }

    /**
     * 获取用户信息
     */
    public User getUserInfo(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException("用户不存在"));
    }

    /**
     * 更新用户基本信息
     */
    @Transactional
    public void updateUserInfo(Long userId, String nickname, String avatar) {
        User user = getUserInfo(userId);
        if (nickname != null && !nickname.isEmpty()) {
            user.setNickname(nickname);
        }
        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatar(avatar);
        }
        userRepository.save(user);
        log.info("用户{}信息已更新", userId);
    }

    /**
     * 更新用户完整资料（包含手机号）- UserController 需要这个方法
     */
    @Transactional
    public void updateProfile(Long userId, String nickname, String avatar, String phone) {
        User user = getUserInfo(userId);
        if (nickname != null && !nickname.isEmpty()) {
            user.setNickname(nickname);
        }
        if (avatar != null && !avatar.isEmpty()) {
            user.setAvatar(avatar);
        }
        if (phone != null && !phone.isEmpty()) {
            user.setPhone(phone);
        }
        userRepository.save(user);
        log.info("用户{}资料已更新", userId);
    }

    /**
     * 更新手机号
     */
    @Transactional
    public void updatePhone(Long userId, String phone) {
        User user = getUserInfo(userId);
        user.setPhone(phone);
        userRepository.save(user);
        log.info("用户{}手机号已更新", userId);
    }

    /**
     * 实名认证申请
     */
    @Transactional
    public void submitVerification(Long userId, String realName, String idCard, String studentCardUrl) {
        User user = getUserInfo(userId);
        user.setRealName(realName);
        user.setIdCard(idCard);
        user.setStudentCardUrl(studentCardUrl);
        user.setVerificationStatus(1); // 待审核
        userRepository.save(user);
        log.info("用户{}已提交实名认证申请", userId);
    }
}