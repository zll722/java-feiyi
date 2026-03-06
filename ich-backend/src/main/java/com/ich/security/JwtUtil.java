package com.ich.security;

import com.ich.common.ResultCode;
import com.ich.exception.BusinessException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类（基于 JJWT 0.12.x API）
 *
 * <p>Token Payload 示例：
 * <pre>
 * {
 *   "userId": 1,
 *   "role":   "ADMIN",
 *   "iat":    1700000000,
 *   "exp":    1700086400
 * }
 * </pre>
 */
@Component
public class JwtUtil {

    private static final String CLAIM_USER_ID = "userId";
    private static final String CLAIM_ROLE    = "role";

    @Value("${ich.jwt.secret}")
    private String secret;

    @Value("${ich.jwt.expire}")
    private long expireSeconds;

    /** 根据 secret 构建签名密钥（HMAC-SHA256，密钥长度需 ≥ 256 bit） */
    private SecretKey getSigningKey() {
        // hutool / standard: 保证密钥足够长
        byte[] keyBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * 生成 JWT Token
     *
     * @param userId 用户 ID
     * @param role   角色字符串（ADMIN / INHERITOR / USER）
     * @return JWT Token 字符串
     */
    public String generateToken(Long userId, String role) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + expireSeconds * 1000);

        return Jwts.builder()
                .claim(CLAIM_USER_ID, userId)
                .claim(CLAIM_ROLE, role)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey(), Jwts.SIG.HS256)
                .compact();
    }

    /**
     * 解析 Token 并返回所有 Claims（若 Token 无效或过期则抛出异常）
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(),
                    "Token 无效或已过期，请重新登录");
        }
    }

    /** 从 Token 中获取 userId */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return claims.get(CLAIM_USER_ID, Long.class);
    }

    /** 从 Token 中获取 role */
    public String getRole(String token) {
        Claims claims = parseToken(token);
        return claims.get(CLAIM_ROLE, String.class);
    }

    /** 校验 Token 是否有效（不抛异常，返回 boolean） */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
