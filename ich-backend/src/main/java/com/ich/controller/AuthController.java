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
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.util.StringUtils;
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

    private final AuthService     authService;
    private final SysUserMapper   sysUserMapper;
    private final PasswordEncoder passwordEncoder;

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
        // userId=0 为硬编码超级管理员（不在数据库中），返回兜底信息
        if (userId == null || userId == 0L) {
            SysUser fallback = new SysUser();
            fallback.setId(0L);
            fallback.setUsername("admin");
            fallback.setNickname("超级管理员");
            fallback.setRole("ADMIN");
            fallback.setStatus(1);
            return Result.ok(fallback);
        }
        SysUser user = sysUserMapper.selectById(userId);
        if (user != null) {
            user.setPassword(null);
        }
        return Result.ok(user);
    }

    /**
     * 更新当前用户个人信息（需要 Token）
     * PUT /api/auth/profile
     */
    @PutMapping("/profile")
    public Result<Void> updateProfile(@RequestBody ProfileUpdateRequest req) {
        Long userId = UserContext.getUserId();
        if (userId == null || userId == 0L) {
            return Result.fail("硬编码超级管理员不支持修改个人信息，请在数据库中创建正式管理员账号");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        if (StringUtils.hasText(req.getNickname())) update.setNickname(req.getNickname());
        if (StringUtils.hasText(req.getEmail()))    update.setEmail(req.getEmail());
        if (StringUtils.hasText(req.getPhone()))    update.setPhone(req.getPhone());
        if (StringUtils.hasText(req.getAvatar()))   update.setAvatar(req.getAvatar());
        sysUserMapper.updateById(update);
        return Result.ok();
    }

    /**
     * 修改当前用户密码（需要 Token）
     * PUT /api/auth/password
     */
    @PutMapping("/password")
    public Result<Void> changePassword(@RequestBody PasswordChangeRequest req) {
        Long userId = UserContext.getUserId();
        SysUser user = sysUserMapper.selectById(userId);
        if (user == null) return Result.fail("用户不存在");
        if (!passwordEncoder.matches(req.getOldPassword(), user.getPassword())) {
            return Result.fail("原密码不正确");
        }
        SysUser update = new SysUser();
        update.setId(userId);
        update.setPassword(passwordEncoder.encode(req.getNewPassword()));
        sysUserMapper.updateById(update);
        return Result.ok();
    }

    /**
     * 登出接口（无状态 JWT，前端清除 Token 即可）
     * POST /api/auth/logout
     */
    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.ok();
    }

    @Data
    public static class ProfileUpdateRequest {
        private String nickname;
        private String email;
        private String phone;
        private String avatar;
    }

    @Data
    public static class PasswordChangeRequest {
        private String oldPassword;
        private String newPassword;
    }
}
