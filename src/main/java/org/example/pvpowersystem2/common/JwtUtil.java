package org.example.pvpowersystem2.common;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * JWT 工具类：负责登录 token 的生成与解析。
 *
 * <p>token 中携带用户ID、用户名、角色，用于无状态鉴权。</p>
 */
@Component
public class JwtUtil {

    /** 签名密钥（从配置读取） */
    @Value("${pv.jwt.secret}")
    private String secret;

    /** token 有效期（毫秒） */
    @Value("${pv.jwt.expire-millis}")
    private long expireMillis;

    /**
     * 生成签名密钥
     */
    private SecretKey getKey() {
        return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成 token
     *
     * @param user 登录用户信息
     * @return JWT 字符串
     */
    public String generateToken(LoginUser user) {
        Date now = new Date();
        Date expire = new Date(now.getTime() + expireMillis);
        return Jwts.builder()
                .setSubject(user.getUsername())
                .claim("userId", user.getUserId())
                .claim("role", user.getRole())
                .setIssuedAt(now)
                .setExpiration(expire)
                .signWith(getKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * 解析 token，还原登录用户信息。
     *
     * @param token JWT 字符串
     * @return 登录用户信息；解析失败返回 null
     */
    public LoginUser parseToken(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            // claim 反序列化后可能是 Integer/Long，统一用 Object 转字符串再转 Long，避免类型转换异常
            Object userIdObj = claims.get("userId");
            Long userId = userIdObj == null ? null : Long.valueOf(String.valueOf(userIdObj));
            String username = claims.getSubject();
            String role = claims.get("role", String.class);
            return new LoginUser(userId, username, role);
        } catch (Exception e) {
            // token 无效、过期、被篡改等，一律视为未登录
            return null;
        }
    }



}
