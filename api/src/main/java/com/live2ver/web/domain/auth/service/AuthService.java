package com.live2ver.web.domain.auth.service;

import com.live2ver.web.domain.auth.dto.request.LoginRequest;
import com.live2ver.web.domain.auth.dto.request.RefreshRequest;
import com.live2ver.web.domain.auth.dto.response.TokenResponse;
import com.live2ver.web.domain.user.entity.User;
import com.live2ver.web.domain.user.repository.UserRepository;
import com.live2ver.web.global.common.jwt.JwtManager;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Map<String, String> refreshTokenStore = new ConcurrentHashMap<>();

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public TokenResponse login(LoginRequest loginRequest) {
        User user = userRepository.findByUsername(loginRequest.username())
            .orElseThrow(() -> new UsernameNotFoundException("사용자를 찾을 수 없습니다."));
        if (!passwordEncoder.matches(loginRequest.password(), user.getPassword())) {
            throw new BadCredentialsException("비밀번호가 일치하지 않습니다.");
        }
        String accessToken = JwtManager.generateAccessToken(user.getUsername());
        String refreshToken = JwtManager.generateRefreshToken(user.getUsername());
        refreshTokenStore.put(user.getUsername(), refreshToken);
        return TokenResponse.of(accessToken, refreshToken);
    }

    public TokenResponse refreshToken(RefreshRequest refreshRequest) {
        String refreshToken = refreshRequest.refreshToken();
        String username = JwtManager.validateAndGetClaims(refreshToken).getSubject();
        if (!refreshToken.equals(refreshTokenStore.get(username))) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        return TokenResponse.of(JwtManager.generateAccessToken(username), refreshToken);
    }
}
