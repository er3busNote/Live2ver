package com.live2ver.web.social.repository;

import com.live2ver.web.social.domain.MemberFollow;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberFollowRepository extends JpaRepository<MemberFollow, MemberFollow.Id> {
    List<MemberFollow> findByFollowingIdOrderByCreatedAtDesc(Long followingId);
    List<MemberFollow> findByFollowerIdOrderByCreatedAtDesc(Long followerId);
}
