package com.ich.dto;

import lombok.Builder;
import lombok.Data;

/**
 * 登录成功响应 DTO
 */
@Data
@Builder
public class LoginResponse {

    /** JWT Token */
    private String token;

    /** 当前用户 ID */
    private Long userId;

    /** 角色（ADMIN / INHERITOR / USER） */
    private String role;

    /** 昵称 */
    private String nickname;

    /** 头像 URL */
    private String avatar;
}
