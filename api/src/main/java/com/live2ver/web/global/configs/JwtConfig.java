package com.live2ver.web.global.configs;

import com.live2ver.web.global.common.properties.JwtProperties;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class JwtConfig {
    private final JwtProperties jwtProperties;
    public JwtConfig(JwtProperties jwtProperties) { this.jwtProperties = jwtProperties; }
    @Bean
    public SecretKey jwtSecretKey() { return Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes()); }
}
