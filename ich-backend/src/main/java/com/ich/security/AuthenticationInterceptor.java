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
import org.springframework.util.AntPathMatcher;
import org.springframework.util.StringUtils;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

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

    private static final List<String> PUBLIC_PATHS = List.of(
            "/api/auth/login",
            "/api/auth/register",
            "/api/portal/**",
            "/files/**",
            "/error"
    );

    private final JwtUtil jwtUtil;
    private final ObjectMapper objectMapper;
    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) throws Exception {

        if (!(handler instanceof HandlerMethod handlerMethod)) {
            return true;
        }

        String requestPath = request.getRequestURI();
        if (isPublicPath(requestPath)) {
            return true;
        }

        String token = resolveToken(request);
        if (!StringUtils.hasText(token)) {
            writeJson(response, Result.fail(ResultCode.UNAUTHORIZED));
            return false;
        }

        Long userId;
        String role;
        try {
            userId = jwtUtil.getUserId(token);
            role = jwtUtil.getRole(token);
        } catch (Exception e) {
            writeJson(response, Result.fail(ResultCode.UNAUTHORIZED.getCode(), e.getMessage()));
            return false;
        }

        UserContext.set(userId, role);

        RequireRole requireRole = handlerMethod.getMethodAnnotation(RequireRole.class);
        if (requireRole == null) {
            requireRole = handlerMethod.getBeanType().getAnnotation(RequireRole.class);
        }
        if (requireRole != null) {
            String[] allowedRoles = requireRole.value();
            boolean hasRole = Arrays.asList(allowedRoles).contains(role);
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
        UserContext.clear();
    }

    private boolean isPublicPath(String requestPath) {
        return PUBLIC_PATHS.stream().anyMatch(pattern -> antPathMatcher.match(pattern, requestPath));
    }

    private String resolveToken(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }

    private void writeJson(HttpServletResponse response, Result<?> result) throws IOException {
        response.setStatus(HttpServletResponse.SC_OK);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.getWriter().write(objectMapper.writeValueAsString(result));
    }
}
