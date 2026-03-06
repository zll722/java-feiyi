package com.ich.service;

import com.ich.dto.LoginRequest;
import com.ich.dto.LoginResponse;
import com.ich.dto.RegisterRequest;

/**
 * 认证 Service
 */
public interface AuthService {

    /**
     * 登录，返回 Token 及用户信息
     */
    LoginResponse login(LoginRequest request);

    /**
     * 注册新用户
     */
    void register(RegisterRequest request);
}

