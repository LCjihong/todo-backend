package com.jared.todo.util;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

@Component
public class JwtUtil {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtil.class);

    @Value("${jwt.secret}")
    private String secretKey;
    @Value("${jwt.expiration:604800000}") // 7天
    private long expiration;

    /**
     * 获取签名秘钥
     */
    private SecretKey getSigningKey() {
        // 确保密钥长度至少256位（32字节）
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成Token
     */
    public String generateToken(Integer userId, String email) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expiration);

        return Jwts.builder()
                .subject(email)
                .claim("userId", userId)
                .claim("email", email)
                .issuedAt(now)
                .expiration(expiryDate)
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * 从Token中提取所有声明
     */
    public Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 从Token中提取用户ID
     */
    public Integer extractUserId(String token) {
        return extractClaims(token).get("userId", Integer.class);
    }
    /**
     * 从Token中提取邮箱
     */
    public String extractEmail(String token) {
        return extractClaims(token).getSubject();
    }
    /**
     * 从Token中提取过期时间
     */
    public Date extractExpiration(String token) {
        return extractClaims(token).getExpiration();
    }
    /**
     * 从Token中提取签发时间
     */
    public Date extractIssuedAt(String token) {
        return extractClaims(token).getIssuedAt();
    }
    /**
     * 检查Token是否过期
     */
    public boolean isTokenExpired(String token) {
        try {
            return extractExpiration(token).before(new Date());
        } catch (Exception e) {
            return true;
        }
    }
    /**
     * 验证Token
     */
    public boolean validateToken(String token) {
        try {
            // 代码会自动验证签名和过期时间
            // 如果token无效或过期，会抛出异常
            Jwts.parser()
                    .verifyWith(getSigningKey())
                    .build()
                    .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.ExpiredJwtException e) {
            // Token过期
            logger.warn("Token已过期: {}", e.getMessage());
        } catch (io.jsonwebtoken.security.SignatureException e) {
            // 签名验证失败
            logger.warn("Token签名验证失败: {}", e.getMessage());
        } catch (io.jsonwebtoken.MalformedJwtException e) {
            // Token格式错误
            logger.warn("Token格式错误: {}", e.getMessage());
        } catch (Exception e) {
            // 其他异常
            logger.warn("JWT验证失败: {}", e.getMessage());
        }
        return false;
    }

    /**
     * 刷新Token（生成新Token，延长时间）
     */
    public String refreshToken(String token) {
        try {
            Claims claims = extractClaims(token);
            Integer userId = claims.get("userId", Integer.class);
            String email = claims.getSubject();

            // 生成新Token
            return generateToken(userId, email);
        } catch (Exception e) {
            throw new RuntimeException("无法刷新Token" , e);
        }
    }

    /**
     * 获取Token剩余有效时间（毫秒）
     */
    public long getTokenRemainingTime(String token) {
        try {
            Date expiration = extractExpiration(token);
            return expiration.getTime() - System.currentTimeMillis();
        } catch (Exception e) {
            return 0;
        }
    }
}
