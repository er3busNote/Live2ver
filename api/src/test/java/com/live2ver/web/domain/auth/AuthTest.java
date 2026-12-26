package com.live2ver.web.domain.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.live2ver.web.domain.auth.dto.request.LoginRequest;
import com.live2ver.web.domain.auth.dto.response.TokenResponse;
import com.live2ver.web.domain.user.entity.User;
import com.live2ver.web.domain.user.repository.UserRepository;
import com.live2ver.web.global.common.response.ResponseHandler;
import com.live2ver.web.global.common.jwt.JwtManager;
import com.live2ver.web.global.common.utils.DateUtil;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class AuthTest {
    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;

    @BeforeEach void setup() {
        userRepository.deleteAll();
        userRepository.save(new User("testuser", new BCryptPasswordEncoder().encode("password"), "test"));
    }

    @Test
    @DisplayName("로그인 및 Refresh Token 정보 확인")
    void loginAndRefreshTokenTest() throws Exception {
        LoginRequest request = new LoginRequest("testuser", "password");
        String loginBody = mockMvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        ResponseHandler<?> loginResponse = objectMapper.readValue(loginBody, ResponseHandler.class);
        TokenResponse tokenResponse = objectMapper.convertValue(loginResponse.data(), TokenResponse.class);
        assertNotNull(tokenResponse.accessToken());
        assertNotNull(tokenResponse.refreshToken());
        String refreshBody = mockMvc.perform(post("/auth/refresh").contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(Map.of("refreshToken", tokenResponse.refreshToken()))))
            .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        ResponseHandler<?> refreshResponse = objectMapper.readValue(refreshBody, ResponseHandler.class);
        TokenResponse renewed = objectMapper.convertValue(refreshResponse.data(), TokenResponse.class);
        assertNotNull(renewed.accessToken());
        assertEquals(tokenResponse.refreshToken(), renewed.refreshToken());
        assertNotEquals(tokenResponse.accessToken(), renewed.accessToken());
        if (JwtManager.validate(tokenResponse.accessToken())) {
            String expiration = DateUtil.toLocalString(JwtManager.validateAndGetClaims(tokenResponse.accessToken()).getExpiration());
            System.out.println("토큰 만료 시간: " + expiration);
        }
    }
}
