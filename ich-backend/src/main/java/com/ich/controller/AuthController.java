package com.ich.controller;

import com.ich.common.Result;
import com.ich.dto.LoginRequest;
import com.ich.dto.LoginResponse;
import com.ich.dto.RegisterRequest;
import com.ich.entity.SysUser;
import com.ich.mapper.SysUserMapper;
import com.ich.security.UserContext;
import com.ich.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 *
 * <p>以下接口均为公开接口，已在 WebMvcConfig 中加入白名单。
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService   authService;
    private final SysUserMapper sysUserMapper;

    /**
     * 登录接口（公开，无需 Token）
     * POST /api/auth/login
     */
    @PostMapping("/login")
    public Result<LoginResponse> login(@RequestBody @Valid LoginRequest request) {
        return Result.ok(authService.login(request));
    }

    /**
     * 注册接口（公开，无需 Token）
     * POST /api/auth/register
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody @Valid RegisterRequest request) {
        authService.register(request);
        return Result.ok();
    }

    /**
     * 获取当前登录用户信息（需要 Token）
     * GET /api/auth/me
     */
    @GetMapping("/me")
    public Result<SysUser> me() {
        Long userId = UserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.ok(user);
    }

    /**
     * 登出接口（无状态 JWT，前端清除 Token 即可）
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }
}
