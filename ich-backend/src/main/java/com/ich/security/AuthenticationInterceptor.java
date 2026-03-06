package com.ich.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ich.common.Result;
import com.ich.common.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

/**
 * 鉴权拦截器
 *
 * <p>拦截逻辑：
 * <ol>
 *   <li>白名单路径 → 直接放行（在 WebMvcConfig 中配置 excludePathPatterns）</li>
 *   <li>无 Token / Token 无效 → 返回 401</li>
 *   <li>Token 有效 → 解析 userId + role 存入 UserContext</li>
 *   <li>目标方法存在 {@link RequireRole} → 检查角色匹配，不匹配则返回 403</li>
 *   <li>放行</li>
 * </ol>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AuthenticationInterceptor implements HandlerInterceptor {

    private final JwtUtil      jwtUtil;
    private final ObjectMapper objectMapper;

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        // 非 Controller 方法（如静态资源）直接放行
        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        // ① 从请求头中提取 Token
        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            writeJson(response, Result.fail(ResultCode.UNAUTHORIZED));
            return false;
        }

        // ② 校验并解析 Token（无效/过期抛出 BusinessException，在此捕获）
        Long   userId;
        String role;
        try {
            userId = jwtUtil.getUserId(token);
            role   = jwtUtil.getRole(token);
        } catch (Exception e) {
            writeJson(response, Result.fail(ResultCode.UNAUTHORIZED.getCode(), e.getMessage()));
            return false;
        }

        // ③ 将用户信息存入 ThreadLocal 供 Service 层使用
        UserContext.set(userId, role);

        // ④ 检查 @RequireRole 注解（方法级优先于类级）
        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null) {
            String[] allowedRoles = requireRole.value();
            boolean  hasRole      = Arrays.asList(allowedRoles).contains(role);
            if (!hasRole) {
                log.warn("用户 [id={}, role={}] 越权访问 [{}]，要求角色: {}",
                        userId, role, request.getRequestURI(), Arrays.toString(allowedRoles));
                UserContext.clear();
                writeJson(response, Result.fail(ResultCode.FORBIDDEN));
                return false;
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler, Exception ex) {
        // 请求结束后清理 ThreadLocal，防止内存泄漏
        UserContext.clear();
    }

    /** 从 Authorization: Bearer <token> 中提取 token */
    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    /** 直接写入 JSON 响应（拦截器中无法使用 @ResponseBody） */
    private void writeJson(HttpServletResponse response, Result<?> result) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
