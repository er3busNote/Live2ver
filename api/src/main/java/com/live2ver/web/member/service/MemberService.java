package com.live2ver.web.member.service;

import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.member.domain.Member;
import com.live2ver.web.member.domain.MemberDevice;
import com.live2ver.web.member.domain.MemberRole;
import com.live2ver.web.member.dto.MemberResponse;
import com.live2ver.web.member.dto.RegisterDeviceRequest;
import com.live2ver.web.member.dto.UpdateProfileRequest;
import com.live2ver.web.member.enums.DeviceType;
import com.live2ver.web.member.enums.MemberStatus;
import com.live2ver.web.member.enums.RoleCode;
import com.live2ver.web.member.repository.MemberDeviceRepository;
import com.live2ver.web.member.repository.MemberRepository;
import com.live2ver.web.member.repository.MemberRoleRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {
    private final MemberRepository memberRepository;
    private final MemberRoleRepository memberRoleRepository;
    private final MemberDeviceRepository memberDeviceRepository;

    public MemberService(
        MemberRepository memberRepository,
        MemberRoleRepository memberRoleRepository,
        MemberDeviceRepository memberDeviceRepository
    ) {
        this.memberRepository = memberRepository;
        this.memberRoleRepository = memberRoleRepository;
        this.memberDeviceRepository = memberDeviceRepository;
    }

    @Transactional(readOnly = true)
    public Member getMemberEntity(Long memberId) {
        return memberRepository.findById(memberId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "회원을 찾을 수 없습니다."));
    }

    @Transactional(readOnly = true)
    public Member getByEmailOrThrow(String email) {
        return memberRepository.findByEmail(email)
            .orElseThrow(() -> new BusinessException(ErrorCode.INVALID_CREDENTIALS));
    }

    @Transactional(readOnly = true)
    public MemberResponse getMe(Long memberId) {
        Member member = getMemberEntity(memberId);
        return MemberResponse.from(member, getRoleNames(memberId));
    }

    @Transactional(readOnly = true)
    public MemberResponse getPublicProfile(Long memberId) {
        return MemberResponse.publicView(getMemberEntity(memberId));
    }

    @Transactional
    public Member createMember(String email, String passwordHash, String nickname, String countryCode, String languageCode) {
        if (email != null && memberRepository.existsByEmail(email)) {
            throw new BusinessException(ErrorCode.DUPLICATE_EMAIL);
        }
        if (memberRepository.existsByNickname(nickname)) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }
        Member member = memberRepository.save(new Member(email, passwordHash, nickname, countryCode, languageCode));
        memberRoleRepository.save(new MemberRole(member.getMemberId(), RoleCode.USER));
        return member;
    }

    @Transactional
    public MemberResponse updateProfile(Long memberId, UpdateProfileRequest request) {
        Member member = getMemberEntity(memberId);
        if (request.nickname() != null && !request.nickname().equals(member.getNickname())
            && memberRepository.existsByNickname(request.nickname())) {
            throw new BusinessException(ErrorCode.DUPLICATE_NICKNAME);
        }
        member.updateProfile(request.nickname(), request.bio(), request.profileImage(), request.languageCode());
        return MemberResponse.from(member, getRoleNames(memberId));
    }

    @Transactional
    public void registerDevice(Long memberId, RegisterDeviceRequest request) {
        upsertDevice(memberId, request.deviceUuid(), request.deviceType(), request.pushToken());
    }

    @Transactional
    public void upsertDevice(Long memberId, String deviceUuid, DeviceType deviceType, String pushToken) {
        if (deviceUuid == null || deviceUuid.isBlank()) return;
        DeviceType resolvedType = deviceType == null ? DeviceType.WEB : deviceType;
        memberDeviceRepository.findByMemberIdAndDeviceUuid(memberId, deviceUuid)
            .ifPresentOrElse(
                device -> device.updateLogin(resolvedType, pushToken),
                () -> memberDeviceRepository.save(new MemberDevice(memberId, deviceUuid, resolvedType, pushToken))
            );
    }

    @Transactional
    public void grantRole(Long memberId, RoleCode roleCode) {
        if (!memberRoleRepository.existsByMemberIdAndRoleCode(memberId, roleCode)) {
            memberRoleRepository.save(new MemberRole(memberId, roleCode));
        }
    }

    @Transactional
    public void markEmailVerified(Long memberId) {
        getMemberEntity(memberId).verifyEmail();
    }

    @Transactional
    public void markPhoneVerified(Long memberId, String phoneNumber) {
        getMemberEntity(memberId).verifyPhone(phoneNumber);
    }

    @Transactional
    public void changeStatus(Long memberId, MemberStatus status) {
        getMemberEntity(memberId).changeStatus(status);
    }

    @Transactional(readOnly = true)
    public List<String> getRoleNames(Long memberId) {
        List<String> roles = memberRoleRepository.findByMemberId(memberId).stream()
            .map(role -> role.getRoleCode().name())
            .toList();
        return roles.isEmpty() ? List.of(RoleCode.USER.name()) : roles;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listAllMembers() {
        return memberRepository.findAll().stream()
            .map(m -> MemberResponse.from(m, getRoleNames(m.getMemberId())))
            .toList();
    }
}
