package com.ich.security;

/**
 * 当前登录用户上下文（基于 ThreadLocal，在拦截器中写入，请求结束后清除）
 */
public class UserContext {

    private static final ThreadLocal<Long>   USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> ROLE    = new ThreadLocal<>();

    public static void set(Long userId, String role) {
        USER_ID.set(userId);
        ROLE.set(role);
    }

    public static Long getUserId() {
        return USER_ID.get();
    }

    public static String getRole() {
        return ROLE.get();
    }

    /** 必须在请求结束时（afterCompletion）调用，防止内存泄漏 */
    public static void clear() {
        USER_ID.remove();
        ROLE.remove();
    }

    /** 便捷判断当前用户是否为指定角色 */
    public static boolean hasRole(String role) {
        return role != null && role.equals(getRole());
    }
}
