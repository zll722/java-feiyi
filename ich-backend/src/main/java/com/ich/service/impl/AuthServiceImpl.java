package com.ich.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ich.common.ResultCode;
import com.ich.dto.LoginRequest;
import com.ich.dto.LoginResponse;
import com.ich.dto.RegisterRequest;
import com.ich.entity.SysUser;
import com.ich.exception.BusinessException;
import com.ich.mapper.SysUserMapper;
import com.ich.security.JwtUtil;
import com.ich.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 认证 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    // =====================================================================
    // 硬编码超级管理员（兜底账号，数据库清空时仍可登录）
    // 用户名: admin   密码: admin123   角色: ADMIN
    // =====================================================================
    private static final String FALLBACK_USERNAME = "admin";
    private static final String FALLBACK_PASSWORD = "admin123";
    private static final String FALLBACK_ROLE     = "ADMIN";
    private static final Long   FALLBACK_USER_ID  = 0L;
    private static final String FALLBACK_NICKNAME = "超级管理员";

    private final SysUserMapper   sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil         jwtUtil;

    @Override
    public LoginResponse login(LoginRequest request) {

        // ① 优先检查是否是硬编码管理员账号（兜底，解决数据库为空时无法登录的问题）
        if (FALLBACK_USERNAME.equals(request.getUsername())
                && FALLBACK_PASSWORD.equals(request.getPassword())) {
            String token = jwtUtil.generateToken(FALLBACK_USER_ID, FALLBACK_ROLE);
            log.info("硬编码管理员登录成功: username={}", FALLBACK_USERNAME);
            return LoginResponse.builder()
                    .token(token)
                    .userId(FALLBACK_USER_ID)
                    .role(FALLBACK_ROLE)
                    .nickname(FALLBACK_NICKNAME)
                    .avatar(null)
                    .build();
        }

        // ② 按用户名查询数据库（自动过滤 deleted=1）
        SysUser user = sysUserMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );

        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // ③ 校验密码
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // ④ 校验账号状态
        if (user.getStatus() == null || user.getStatus() != 1) {
            // 传承人账号被管理员从 0 改为可用前，给出专属提示
            if ("INHERITOR".equals(user.getRole())) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(),
                        "传承人账号正在等待管理员审核，审核通过后即可登录，请耐心等待");
            }
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用，请联系管理员");
        }

        // ⑤ 签发 JWT（Payload 含 userId + role）
        String token = jwtUtil.generateToken(user.getId(), user.getRole());

        log.info("用户登录成功: id={}, username={}, role={}", user.getId(), user.getUsername(), user.getRole());

        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .role(user.getRole())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .build();
    }

    @Override
    public void register(RegisterRequest request) {
        // ① 校验用户名是否已被占用
        Long count = sysUserMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, request.getUsername())
        );
        if (count != null && count > 0) {
            throw new BusinessException("该用户名已被注册，请换一个");
        }

        // ② 角色只允许 USER 或 INHERITOR
        String role = request.getRole();
        if (!"USER".equals(role) && !"INHERITOR".equals(role)) {
            role = "USER";
        }

        // ③ 构建用户并写库
        // 传承人注册后需等待管理员审核（status=0），普通用户直接激活（status=1）
        int initialStatus = "INHERITOR".equals(role) ? 0 : 1;

        SysUser newUser = new SysUser();
        newUser.setUsername(request.getUsername());
        newUser.setPassword(passwordEncoder.encode(request.getPassword()));
        newUser.setRole(role);
        newUser.setNickname(request.getUsername()); // 默认昵称与账号相同
        newUser.setStatus(initialStatus);            // 传承人=0待审，普通用户=1正常
        newUser.setCreateTime(LocalDateTime.now());
        newUser.setUpdateTime(LocalDateTime.now());

        sysUserMapper.insert(newUser);
        log.info("新用户注册成功: username={}, role={}", newUser.getUsername(), newUser.getRole());
    }
}
