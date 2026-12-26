package com.live2ver.web.auth.service;

import com.live2ver.web.auth.domain.MemberAuthProvider;
import com.live2ver.web.auth.domain.RefreshToken;
import com.live2ver.web.auth.dto.*;
import com.live2ver.web.auth.repository.MemberAuthProviderRepository;
import com.live2ver.web.auth.repository.RefreshTokenRepository;
import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.common.security.JwtManager;
import com.live2ver.web.common.util.UuidManager;
import com.live2ver.web.member.domain.Member;
import com.live2ver.web.member.enums.MemberStatus;
import com.live2ver.web.member.service.MemberService;
import io.jsonwebtoken.Claims;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final MemberService memberService;
    private final RefreshTokenRepository refreshTokenRepository;
    private final MemberAuthProviderRepository authProviderRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtManager jwtManager;

    public AuthService(
        MemberService memberService,
        RefreshTokenRepository refreshTokenRepository,
        MemberAuthProviderRepository authProviderRepository,
        PasswordEncoder passwordEncoder,
        JwtManager jwtManager
    ) {
        this.memberService = memberService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.authProviderRepository = authProviderRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtManager = jwtManager;
    }

    @Transactional
    public TokenResponse signup(SignupRequest request) {
        String encoded = passwordEncoder.encode(request.password());
        Member member = memberService.createMember(
            request.email().toLowerCase(Locale.ROOT),
            encoded,
            request.nickname(),
            request.countryCode(),
            request.languageCode()
        );
        memberService.upsertDevice(member.getMemberId(), request.deviceUuid(), request.deviceType(), null);
        return issueTokens(member, request.deviceUuid());
    }

    @Transactional
    public TokenResponse login(LoginRequest request) {
        Member member = memberService.getByEmailOrThrow(request.email().toLowerCase(Locale.ROOT));
        if (member.getMemberStatus() != MemberStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "이용이 제한된 계정입니다.");
        }
        if (member.getPasswordHash() == null || !passwordEncoder.matches(request.password(), member.getPasswordHash())) {
            throw new BusinessException(ErrorCode.INVALID_CREDENTIALS);
        }
        memberService.upsertDevice(member.getMemberId(), request.deviceUuid(), request.deviceType(), request.pushToken());
        return issueTokens(member, request.deviceUuid());
    }

    @Transactional
    public TokenResponse socialLogin(String provider, SocialLoginRequest request) {
        String normalizedProvider = provider.toUpperCase(Locale.ROOT);
        MemberAuthProvider link = authProviderRepository
            .findByProviderAndProviderUserId(normalizedProvider, request.providerUserId())
            .orElseGet(() -> {
                String baseNickname = (request.nickname() == null || request.nickname().isBlank())
                    ? normalizedProvider.toLowerCase(Locale.ROOT) + "_" + UuidManager.generateId().substring(0, 8)
                    : request.nickname();
                Member newMember = memberService.createMember(
                    request.email() == null ? null : request.email().toLowerCase(Locale.ROOT),
                    null,
                    baseNickname,
                    null,
                    "ko"
                );
                return authProviderRepository.save(new MemberAuthProvider(
                    newMember.getMemberId(), normalizedProvider, request.providerUserId(), request.email()
                ));
            });

        Member member = memberService.getMemberEntity(link.getMemberId());
        if (member.getMemberStatus() != MemberStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "이용이 제한된 계정입니다.");
        }
        memberService.upsertDevice(member.getMemberId(), request.deviceUuid(), request.deviceType(), null);
        return issueTokens(member, request.deviceUuid());
    }

    @Transactional
    public TokenResponse refresh(RefreshRequest request) {
        Claims claims;
        try {
            claims = jwtManager.parseAndValidate(request.refreshToken());
        } catch (RuntimeException ex) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }
        if (!"REFRESH".equals(claims.get("tokenType", String.class))) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        String tokenHash = UuidManager.sha256Hex(request.refreshToken());
        RefreshToken stored = refreshTokenRepository.findByTokenHash(tokenHash)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_TOKEN));
        if (stored.isRevoked() || stored.isExpired()) {
            throw new BusinessException(ErrorCode.INVALID_TOKEN);
        }

        // Refresh Token Rotation: revoke previous token and issue a fresh pair
        stored.revoke();
        Member member = memberService.getMemberEntity(stored.getMemberId());
        return issueTokens(member, request.deviceUuid() != null ? request.deviceUuid() : stored.getDeviceUuid());
    }

    @Transactional
    public void logout(Long memberId, String refreshToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            String hash = UuidManager.sha256Hex(refreshToken);
            refreshTokenRepository.findByTokenHash(hash)
                .filter(rt -> rt.getMemberId().equals(memberId))
                .ifPresent(RefreshToken::revoke);
            return;
        }
        refreshTokenRepository.findByMemberIdAndRevokedAtIsNull(memberId).forEach(RefreshToken::revoke);
    }

    @Transactional
    public void verifyEmail(Long memberId, VerifyRequest request) {
        if (request.code().length() < 4) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "유효하지 않은 인증 코드입니다.");
        }
        memberService.markEmailVerified(memberId);
    }

    @Transactional
    public void verifyPhone(Long memberId, VerifyRequest request) {
        if (request.code().length() < 4) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "유효하지 않은 인증 코드입니다.");
        }
        memberService.markPhoneVerified(memberId, request.target());
    }

    private TokenResponse issueTokens(Member member, String deviceUuid) {
        List<String> roles = memberService.getRoleNames(member.getMemberId());
        String accessToken = jwtManager.generateAccessToken(member.getMemberId(), member.getMemberUuid(), member.getNickname(), roles);
        String refreshToken = jwtManager.generateRefreshToken(member.getMemberId(), member.getMemberUuid());
        String tokenHash = UuidManager.sha256Hex(refreshToken);
        refreshTokenRepository.save(new RefreshToken(
            member.getMemberId(), deviceUuid, tokenHash, jwtManager.calculateRefreshExpiry()
        ));
        return new TokenResponse(
            accessToken,
            refreshToken,
            jwtManager.getAccessExpirationSeconds(),
            member.getMemberId(),
            member.getMemberUuid(),
            member.getNickname(),
            roles
        );
    }
}
