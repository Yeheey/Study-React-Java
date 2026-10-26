package com.student.manager.security;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 令牌工具类（负责令牌的生成、解析和验证）
 *
 * 【JWT 是什么？对前端开发者怎么理解？】
 * JWT (JSON Web Token) 类似前端中的 token 机制：
 *   1. 用户登录成功 → 后端生成一个 JWT 字符串返回给前端
 *   2. 前端把 JWT 存到 localStorage/cookie
 *   3. 后续请求在 Header 中带上：Authorization: Bearer <jwt>
 *   4. 后端验证 JWT 的签名是否合法、是否过期
 *
 * JWT 由三部分组成（用 . 分隔）：
 *   - Header：算法类型（如 HS256）
 *   - Payload：数据（如用户名、过期时间）
 *   - Signature：签名（用密钥对前两部分签名，防篡改）
 *
 * 【@Component】
 * 告诉 Spring 管理这个类，自动创建单例实例并注入到需要使用的地方
 * 类似前端中把工具函数注册到全局 context/store 中
 *
 * 【@Value("${jwt.secret}")】
 * 从配置文件 application.yml 中读取 jwt.secret 的值
 * 类似前端中 process.env.REACT_APP_JWT_SECRET 读取环境变量
 */
@Component
public class JwtTokenProvider {

    /** JWT 签名密钥（从 application.yml 的 jwt.secret 读取） */
    @Value("${jwt.secret}")
    private String secret;

    /** JWT 过期时间，单位毫秒（从 application.yml 的 jwt.expiration 读取） */
    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * 获取签名密钥
     * 将字符串密钥转换为 HMAC-SHA 算法所需的 SecretKey 对象
     */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 JWT 令牌
     *
     * @param userDetails Spring Security 的用户信息对象，包含用户名、权限等
     * @return 生成的 JWT 字符串
     */
    public String generateToken(UserDetails userDetails) {
        return Jwts.builder()
                .subject(userDetails.getUsername())           // 设置主题（用户名）
                .issuedAt(new Date())                         // 设置签发时间
                .expiration(new Date(System.currentTimeMillis() + expiration)) // 设置过期时间
                .signWith(getSigningKey())                    // 用密钥签名
                .compact();                                   // 生成最终字符串
    }

    /**
     * 从令牌中解析用户名
     * 解析 JWT 的 payload 部分，取出 subject 字段（即用户名）
     */
    public String getUsernameFromToken(String token) {
        return getClaims(token).getPayload().getSubject();
    }

    /**
     * 验证令牌是否有效
     * 检查签名是否正确、是否过期、格式是否合法
     * 如果令牌无效会返回 false，不会抛出异常
     */
    public boolean validateToken(String token) {
        try {
            getClaims(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            // JwtException：签名不匹配或令牌过期
            // IllegalArgumentException：令牌格式不正确
            return false;
        }
    }

    /**
     * 解析令牌的 Claims（载荷部分）
     * 类似前端的 JSON.parse(atob(jwt.split('.')[1]))
     */
    private Jws<Claims> getClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())  // 设置验证密钥
                .build()
                .parseSignedClaims(token);    // 解析并验证签名
    }
}
