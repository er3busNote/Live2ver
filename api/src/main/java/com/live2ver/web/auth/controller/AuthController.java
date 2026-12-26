package com.live2ver.web.auth.controller;

import com.live2ver.web.auth.dto.*;
import com.live2ver.web.auth.service.AuthService;
import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<TokenResponse>> signup(@Valid @RequestBody SignupRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.created("회원가입이 완료되었습니다.", authService.signup(request)));
    }

    @PostMapping("/login")
    public ApiResponse<TokenResponse> login(@Valid @RequestBody LoginRequest request) {
        return ApiResponse.ok("로그인되었습니다.", authService.login(request));
    }

    @PostMapping("/social/{provider}")
    public ApiResponse<TokenResponse> socialLogin(
        @PathVariable String provider,
        @Valid @RequestBody SocialLoginRequest request
    ) {
        return ApiResponse.ok("소셜 로그인되었습니다.", authService.socialLogin(provider, request));
    }

    @PostMapping("/refresh")
    public ApiResponse<TokenResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        return ApiResponse.ok("토큰이 갱신되었습니다.", authService.refresh(request));
    }

    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestBody(required = false) RefreshRequest request) {
        Long memberId = SecurityUtils.getCurrentMemberId();
        authService.logout(memberId, request == null ? null : request.refreshToken());
        return ApiResponse.okMessage("로그아웃되었습니다.");
    }

    @PostMapping("/verify/email")
    public ApiResponse<Void> verifyEmail(@Valid @RequestBody VerifyRequest request) {
        authService.verifyEmail(SecurityUtils.getCurrentMemberId(), request);
        return ApiResponse.okMessage("이메일 인증이 완료되었습니다.");
    }

    @PostMapping("/verify/phone")
    public ApiResponse<Void> verifyPhone(@Valid @RequestBody VerifyRequest request) {
        authService.verifyPhone(SecurityUtils.getCurrentMemberId(), request);
        return ApiResponse.okMessage("휴대전화 인증이 완료되었습니다.");
    }
}
