package com.live2ver.web.social.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.moderation.domain.Report;
import com.live2ver.web.moderation.dto.CreateReportRequest;
import com.live2ver.web.moderation.service.ModerationService;
import com.live2ver.web.social.domain.SocialPost;
import com.live2ver.web.social.domain.SocialPostComment;
import com.live2ver.web.social.dto.CreateCommentRequest;
import com.live2ver.web.social.dto.CreatePostRequest;
import com.live2ver.web.social.service.SocialService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
public class SocialController {
    private final SocialService socialService;
    private final ModerationService moderationService;

    public SocialController(SocialService socialService, ModerationService moderationService) {
        this.socialService = socialService;
        this.moderationService = moderationService;
    }

    @PostMapping("/members/{memberId}/follow")
    public ApiResponse<Void> follow(@PathVariable Long memberId) {
        socialService.follow(SecurityUtils.getCurrentMemberId(), memberId);
        return ApiResponse.okMessage("팔로우했습니다.");
    }

    @DeleteMapping("/members/{memberId}/follow")
    public ApiResponse<Void> unfollow(@PathVariable Long memberId) {
        socialService.unfollow(SecurityUtils.getCurrentMemberId(), memberId);
        return ApiResponse.okMessage("언팔로우했습니다.");
    }

    @PostMapping("/members/{memberId}/block")
    public ApiResponse<Void> block(@PathVariable Long memberId) {
        socialService.block(SecurityUtils.getCurrentMemberId(), memberId);
        return ApiResponse.okMessage("차단했습니다.");
    }

    @DeleteMapping("/members/{memberId}/block")
    public ApiResponse<Void> unblock(@PathVariable Long memberId) {
        socialService.unblock(SecurityUtils.getCurrentMemberId(), memberId);
        return ApiResponse.okMessage("차단을 해제했습니다.");
    }

    @GetMapping("/social/followers")
    public ApiResponse<List<Long>> followers() {
        return ApiResponse.ok(socialService.getFollowers(SecurityUtils.getCurrentMemberId()));
    }

    @GetMapping("/social/followings")
    public ApiResponse<List<Long>> followings() {
        return ApiResponse.ok(socialService.getFollowings(SecurityUtils.getCurrentMemberId()));
    }

    @PostMapping("/social/posts")
    public ResponseEntity<ApiResponse<SocialPost>> createPost(@Valid @RequestBody CreatePostRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.created("게시물이 작성되었습니다.",
                socialService.createPost(SecurityUtils.getCurrentMemberId(), request)));
    }

    @GetMapping("/social/feed")
    public ApiResponse<List<SocialPost>> feed() {
        return ApiResponse.ok(socialService.getFeed());
    }

    @PostMapping("/social/posts/{postId}/likes")
    public ApiResponse<SocialPost> like(@PathVariable Long postId) {
        return ApiResponse.ok(socialService.likePost(SecurityUtils.getCurrentMemberId(), postId));
    }

    @PostMapping("/social/posts/{postId}/comments")
    public ApiResponse<SocialPostComment> comment(
        @PathVariable Long postId,
        @Valid @RequestBody CreateCommentRequest request
    ) {
        return ApiResponse.ok(socialService.commentPost(SecurityUtils.getCurrentMemberId(), postId, request));
    }

    @PostMapping("/social/reports")
    public ResponseEntity<ApiResponse<Report>> report(@Valid @RequestBody CreateReportRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.created("신고가 접수되었습니다.",
                moderationService.createReport(SecurityUtils.getCurrentMemberId(), request)));
    }
}
