package com.hubu.cloud.service.impl;

import com.hubu.cloud.entity.User;
import com.hubu.cloud.service.JwtService;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;
import java.util.Map;

@Service
public class JwtServiceImpl implements JwtService {
    // 建议密钥放配置文件，这里演示用
    private static final String SECRET_KEY = "change-me-to-a-random-string-of-at-least-64-characters-000000000000";
    private static final long EXPIRATION = 1000L * 60 * 60 * 24; // 24小时

    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(SECRET_KEY.getBytes());
    }

    @Override
    public String generateToken(User user, Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION))
                .signWith(getSigningKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    @Override
    public String validateAndGetUsername(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(getSigningKey())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (JwtException e) {
            throw new IllegalArgumentException("无效的Token");
        }
    }

    @Override
    public boolean isTokenValid(String token, User user) {
        String username = validateAndGetUsername(token);
        return username.equals(user.getUsername());
    }
}
