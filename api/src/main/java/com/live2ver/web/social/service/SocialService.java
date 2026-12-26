package com.live2ver.web.social.service;

import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.member.service.MemberService;
import com.live2ver.web.social.domain.*;
import com.live2ver.web.social.dto.CreateCommentRequest;
import com.live2ver.web.social.dto.CreatePostRequest;
import com.live2ver.web.social.repository.*;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SocialService {
    private final MemberFollowRepository followRepository;
    private final MemberBlockRepository blockRepository;
    private final SocialPostRepository postRepository;
    private final SocialPostLikeRepository likeRepository;
    private final SocialPostCommentRepository commentRepository;
    private final MemberService memberService;

    public SocialService(
        MemberFollowRepository followRepository,
        MemberBlockRepository blockRepository,
        SocialPostRepository postRepository,
        SocialPostLikeRepository likeRepository,
        SocialPostCommentRepository commentRepository,
        MemberService memberService
    ) {
        this.followRepository = followRepository;
        this.blockRepository = blockRepository;
        this.postRepository = postRepository;
        this.likeRepository = likeRepository;
        this.commentRepository = commentRepository;
        this.memberService = memberService;
    }

    @Transactional
    public void follow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "자기 자신을 팔로우할 수 없습니다.");
        }
        memberService.getMemberEntity(followingId);
        MemberFollow.Id id = new MemberFollow.Id(followerId, followingId);
        if (!followRepository.existsById(id)) {
            followRepository.save(new MemberFollow(followerId, followingId));
        }
    }

    @Transactional
    public void unfollow(Long followerId, Long followingId) {
        followRepository.deleteById(new MemberFollow.Id(followerId, followingId));
    }

    @Transactional
    public void block(Long blockerId, Long blockedId) {
        if (blockerId.equals(blockedId)) {
            throw new BusinessException(ErrorCode.BUSINESS_RULE_VIOLATION, "자기 자신을 차단할 수 없습니다.");
        }
        memberService.getMemberEntity(blockedId);
        MemberBlock.Id id = new MemberBlock.Id(blockerId, blockedId);
        if (!blockRepository.existsById(id)) {
            blockRepository.save(new MemberBlock(blockerId, blockedId));
        }
    }

    @Transactional
    public void unblock(Long blockerId, Long blockedId) {
        blockRepository.deleteById(new MemberBlock.Id(blockerId, blockedId));
    }

    @Transactional(readOnly = true)
    public List<Long> getFollowers(Long memberId) {
        return followRepository.findByFollowingIdOrderByCreatedAtDesc(memberId).stream()
            .map(MemberFollow::getFollowerId).toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getFollowings(Long memberId) {
        return followRepository.findByFollowerIdOrderByCreatedAtDesc(memberId).stream()
            .map(MemberFollow::getFollowingId).toList();
    }

    @Transactional
    public SocialPost createPost(Long authorId, CreatePostRequest request) {
        return postRepository.save(new SocialPost(authorId, request.content(), request.mediaUrl()));
    }

    @Transactional(readOnly = true)
    public List<SocialPost> getFeed() {
        return postRepository.findByPostStatusOrderByPostIdDesc("ACTIVE");
    }

    @Transactional
    public SocialPost likePost(Long memberId, Long postId) {
        SocialPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시물을 찾을 수 없습니다."));
        SocialPostLike.Id id = new SocialPostLike.Id(postId, memberId);
        if (!likeRepository.existsById(id)) {
            likeRepository.save(new SocialPostLike(postId, memberId));
            post.incrementLike();
        }
        return post;
    }

    @Transactional
    public SocialPostComment commentPost(Long memberId, Long postId, CreateCommentRequest request) {
        SocialPost post = postRepository.findById(postId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "게시물을 찾을 수 없습니다."));
        post.incrementComment();
        return commentRepository.save(new SocialPostComment(postId, memberId, request.content()));
    }
}
