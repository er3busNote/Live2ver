package com.live2ver.web.member.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.member.dto.MemberResponse;
import com.live2ver.web.member.dto.RegisterDeviceRequest;
import com.live2ver.web.member.dto.UpdateProfileRequest;
import com.live2ver.web.member.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/members")
public class MemberController {
    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @GetMapping("/me")
    public ApiResponse<MemberResponse> getMe() {
        return ApiResponse.ok(memberService.getMe(SecurityUtils.getCurrentMemberId()));
    }

    @PatchMapping("/me")
    public ApiResponse<MemberResponse> updateMe(@Valid @RequestBody UpdateProfileRequest request) {
        return ApiResponse.ok("프로필이 수정되었습니다.",
            memberService.updateProfile(SecurityUtils.getCurrentMemberId(), request));
    }

    @PostMapping("/me/devices")
    public ApiResponse<Void> registerDevice(@Valid @RequestBody RegisterDeviceRequest request) {
        memberService.registerDevice(SecurityUtils.getCurrentMemberId(), request);
        return ApiResponse.okMessage("기기가 등록되었습니다.");
    }

    @GetMapping("/{memberId}")
    public ApiResponse<MemberResponse> getMember(@PathVariable Long memberId) {
        return ApiResponse.ok(memberService.getPublicProfile(memberId));
    }
}
