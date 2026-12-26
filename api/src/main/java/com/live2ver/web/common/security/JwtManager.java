package com.live2ver.web.common.security;

import com.live2ver.web.common.util.UuidManager;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import java.time.Instant;
import java.util.Date;
import java.util.List;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtManager {
    private final SecretKey secretKey;
    private final JwtProperties properties;

    public JwtManager(SecretKey secretKey, JwtProperties properties) {
        this.secretKey = secretKey;
        this.properties = properties;
    }

    public String generateAccessToken(Long memberId, String memberUuid, String nickname, List<String> roles) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(properties.getAccessExpirationMs());
        return Jwts.builder()
            .subject(memberUuid)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiresAt))
            .claim("jti", UuidManager.generateUuid())
            .claim("memberId", memberId)
            .claim("nickname", nickname)
            .claim("roles", roles)
            .claim("tokenType", "ACCESS")
            .signWith(secretKey)
            .compact();
    }

    public String generateRefreshToken(Long memberId, String memberUuid) {
        Instant now = Instant.now();
        Instant expiresAt = now.plusMillis(properties.getRefreshExpirationMs());
        return Jwts.builder()
            .subject(memberUuid)
            .issuedAt(Date.from(now))
            .expiration(Date.from(expiresAt))
            .claim("jti", UuidManager.generateUuid())
            .claim("memberId", memberId)
            .claim("tokenType", "REFRESH")
            .signWith(secretKey)
            .compact();
    }

    public Claims parseAndValidate(String token) {
        Jws<Claims> jws = Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
        return jws.getPayload();
    }

    public long getAccessExpirationSeconds() {
        return properties.getAccessExpirationMs() / 1000L;
    }

    public Instant calculateRefreshExpiry() {
        return Instant.now().plusMillis(properties.getRefreshExpirationMs());
    }
}
