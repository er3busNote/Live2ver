package com.live2ver.web.social.repository;

import com.live2ver.web.social.domain.SocialPostLike;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SocialPostLikeRepository extends JpaRepository<SocialPostLike, SocialPostLike.Id> {}
