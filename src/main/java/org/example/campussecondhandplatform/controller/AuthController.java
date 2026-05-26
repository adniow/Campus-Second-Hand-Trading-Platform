package org.example.campussecondhandplatform.controller;

import org.example.campussecondhandplatform.dto.LoginDTO;
import org.example.campussecondhandplatform.dto.RegisterDTO;
import org.example.campussecondhandplatform.service.UserService;
import org.example.campussecondhandplatform.util.JwtUtil;
import org.example.campussecondhandplatform.util.Result;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserService userService;
    private final JwtUtil jwtUtil;  // 添加 JwtUtil

    @PostMapping("/register")
    public Result<?> register(@Valid @RequestBody RegisterDTO registerDTO) {
        return Result.success(userService.register(registerDTO));
    }

    @PostMapping("/login")
    public Result<?> login(@Valid @RequestBody LoginDTO loginDTO) {
        return Result.success(userService.login(loginDTO));
    }

    @PostMapping("/logout")
    public Result<?> logout(@RequestHeader("Authorization") String token) {
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            Long userId = jwtUtil.getUserIdFromToken(token);
            if (userId != null) {
                userService.logout(userId);
            }
        }
        return Result.success("登出成功");
    }

    @GetMapping("/info")
    public Result<?> getUserInfo(@RequestAttribute Long userId) {
        return Result.success(userService.getUserInfo(userId));
    }
}