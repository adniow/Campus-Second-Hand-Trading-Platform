package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.entity.User;
import org.example.campussecondhandplatform.service.UserService;
import org.example.campussecondhandplatform.util.Result;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/user")  // 去掉 /api，因为 context-path 已经包含了
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取当前用户信息
     * GET /api/user/info
     */
    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestAttribute Long userId) {
        log.info("获取用户信息, userId: {}", userId);
        try {
            User user = userService.getUserInfo(userId);
            if (user != null) {
                return Result.success(user);
            } else {
                return Result.error("用户不存在");
            }
        } catch (Exception e) {
            log.error("获取用户信息失败", e);
            return Result.error("系统内部错误");
        }
    }

    /**
     * 更新用户资料
     * PUT /api/user/profile
     */
    @PutMapping("/profile")
    public Result<?> updateProfile(
            @RequestAttribute Long userId,
            @RequestParam(required = false) String nickname,
            @RequestParam(required = false) String avatar,
            @RequestParam(required = false) String phone) {
        log.info("更新用户资料, userId: {}, nickname: {}, phone: {}", userId, nickname, phone);
        userService.updateProfile(userId, nickname, avatar, phone);
        return Result.success("更新成功");
    }

    /**
     * 更新昵称
     * PUT /api/user/nickname
     */
    @PutMapping("/nickname")
    public Result<?> updateNickname(
            @RequestAttribute Long userId,
            @RequestParam String nickname) {
        log.info("更新昵称, userId: {}, nickname: {}", userId, nickname);
        userService.updateUserInfo(userId, nickname, null);
        return Result.success("昵称更新成功");
    }

    /**
     * 更新头像
     * PUT /api/user/avatar
     */
    @PutMapping("/avatar")
    public Result<?> updateAvatar(
            @RequestAttribute Long userId,
            @RequestParam String avatar) {
        log.info("更新头像, userId: {}, avatar: {}", userId, avatar);
        userService.updateUserInfo(userId, null, avatar);
        return Result.success("头像更新成功");
    }

    /**
     * 更新手机号
     * PUT /api/user/phone
     */
    @PutMapping("/phone")
    public Result<?> updatePhone(
            @RequestAttribute Long userId,
            @RequestParam String phone) {
        log.info("更新手机号, userId: {}, phone: {}", userId, phone);
        userService.updatePhone(userId, phone);
        return Result.success("手机号更新成功");
    }

    /**
     * 提交实名认证
     * POST /api/user/verification
     */
    @PostMapping("/verification")
    public Result<?> submitVerification(
            @RequestAttribute Long userId,
            @RequestParam String realName,
            @RequestParam String idCard,
            @RequestParam String studentCardUrl) {
        log.info("提交实名认证, userId: {}, realName: {}", userId, realName);
        userService.submitVerification(userId, realName, idCard, studentCardUrl);
        return Result.success("实名认证申请已提交，请等待审核");
    }

    /**
     * 获取实名认证状态
     * GET /api/user/verification/status
     */
    @GetMapping("/verification/status")
    public Result<?> getVerificationStatus(@RequestAttribute Long userId) {
        User user = userService.getUserInfo(userId);
        return Result.success(user.getVerificationStatus());
    }
}