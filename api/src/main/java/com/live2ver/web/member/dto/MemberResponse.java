package com.live2ver.web.member.dto;

import com.live2ver.web.member.domain.Member;
import java.time.Instant;
import java.util.List;

public record MemberResponse(
    Long memberId,
    String memberUuid,
    String email,
    String nickname,
    String bio,
    String profileImage,
    String memberStatus,
    String countryCode,
    String languageCode,
    boolean emailVerified,
    boolean phoneVerified,
    List<String> roles,
    Instant createdAt
) {
    public static MemberResponse from(Member member, List<String> roles) {
        return new MemberResponse(
            member.getMemberId(),
            member.getMemberUuid(),
            member.getEmail(),
            member.getNickname(),
            member.getBio(),
            member.getProfileImage(),
            member.getMemberStatus().name(),
            member.getCountryCode(),
            member.getLanguageCode(),
            member.isEmailVerified(),
            member.isPhoneVerified(),
            roles,
            member.getCreatedAt()
        );
    }

    public static MemberResponse publicView(Member member) {
        return new MemberResponse(
            member.getMemberId(),
            member.getMemberUuid(),
            null,
            member.getNickname(),
            member.getBio(),
            member.getProfileImage(),
            member.getMemberStatus().name(),
            member.getCountryCode(),
            member.getLanguageCode(),
            member.isEmailVerified(),
            member.isPhoneVerified(),
            List.of(),
            member.getCreatedAt()
        );
    }
}
