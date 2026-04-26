package com.ich.config;

import com.ich.security.AuthenticationInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置：注册鉴权拦截器，并配置跨域（开发期允许全域）
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final AuthenticationInterceptor authenticationInterceptor;

    @Value("${ich.upload.base-path}")
    private String uploadBasePath;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authenticationInterceptor)
                .addPathPatterns("/api/**")           // 拦截所有 /api/** 路径
                .excludePathPatterns(                 // 公开接口白名单
                        "/api/auth/login",
                        "/api/auth/register",
                        // 前台展示接口（已审核项目/传承人公开信息）
                        "/api/portal/projects/**",
                        "/api/portal/inheritors/**",
                        "/api/portal/lineage/**",
                        "/api/portal/categories",
                        "/api/portal/regions",
                        "/api/portal/banners",
                        "/api/portal/activities",
                        "/api/portal/activities/**",
                        "/api/portal/announcements/**",
                        "/api/portal/comments/**",
                        "/api/portal/comments",
                        "/api/portal/home/stats",
                        "/files/**",
                        "/error"
                );
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将相对/绝对路径统一转为绝对路径后挂载，避免工作目录差异
        String absPath = java.nio.file.Paths.get(uploadBasePath).toAbsolutePath().toString()
                .replace("\\", "/");
        if (!absPath.endsWith("/")) absPath = absPath + "/";
        registry.addResourceHandler("/files/**")
                .addResourceLocations("file:" + absPath);
    }
}
