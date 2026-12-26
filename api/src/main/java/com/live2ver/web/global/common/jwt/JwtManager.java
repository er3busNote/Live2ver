package com.live2ver.web.global.common.jwt;

import com.live2ver.web.global.common.uuid.UuidManager;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwsHeader;
import io.jsonwebtoken.Jwts;
import java.util.Date;
import javax.crypto.SecretKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class JwtManager {
    private static final Logger log = LoggerFactory.getLogger(JwtManager.class);
    private static final long ACCESS_TOKEN_EXPIRATION_MS = 1000L * 60 * 15;
    private static final long REFRESH_TOKEN_EXPIRATION_MS = 1000L * 60 * 60 * 24 * 7;
    private static volatile SecretKey key;
    private JwtManager() {}

    public static void init(SecretKey secretKey) { key = secretKey; }
    private static SecretKey getKey() {
        if (key == null) synchronized (JwtManager.class) {
            if (key == null) key = Jwts.SIG.HS256.key().build();
        }
        return key;
    }
    public static String generateAccessToken(String username) {
        Date now = new Date();
        return Jwts.builder().subject(username).issuedAt(now)
            .expiration(new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS))
            .claim("jti", UuidManager.generateUuid()).signWith(getKey()).compact();
    }
    public static String generateRefreshToken(String username) {
        Date now = new Date();
        return Jwts.builder().subject(username).issuedAt(now)
            .expiration(new Date(now.getTime() + REFRESH_TOKEN_EXPIRATION_MS))
            .signWith(getKey()).compact();
    }
    public static boolean validate(String token) {
        try { validateAndGetClaims(token); return true; }
        catch (RuntimeException e) { log.info("Invalid JWT token: {}", e.getMessage()); return false; }
    }
    public static Claims validateAndGetClaims(String token) {
        Jws<Claims> jwt = Jwts.parser().verifyWith(getKey()).build().parseSignedClaims(token);
        Claims claims = jwt.getPayload();
        Date expiration = claims.getExpiration();
        if (expiration != null && expiration.before(new Date())) {
            throw new ExpiredJwtException((JwsHeader) jwt.getHeader(), claims, "Expired JWT token");
        }
        return claims;
    }
}
