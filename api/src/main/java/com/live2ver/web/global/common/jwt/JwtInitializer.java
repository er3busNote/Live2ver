package com.live2ver.web.global.common.jwt;

import jakarta.annotation.PostConstruct;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Component;

@Component
public class JwtInitializer {
    private final SecretKey key;
    public JwtInitializer(SecretKey key) { this.key = key; }
    @PostConstruct public void init() { JwtManager.init(key); }
}
