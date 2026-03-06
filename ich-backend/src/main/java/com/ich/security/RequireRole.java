package com.ich.security;

import java.lang.annotation.*;

/**
 * 接口权限注解 — 标注允许访问的角色
 *
 * <p>示例：
 * <pre>
 *   // 仅管理员可访问
 *   &#064;RequireRole("ADMIN")
 *
 *   // 管理员或传承人均可访问
 *   &#064;RequireRole({"ADMIN", "INHERITOR"})
 * </pre>
 *
 * <p>不加此注解的接口将被视为"需要登录但不限角色"。
 * 完全公开的接口需配置在 application.yml 的白名单中。
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireRole {

    /** 允许访问的角色列表（ADMIN / INHERITOR / USER） */
    String[] value();
}
