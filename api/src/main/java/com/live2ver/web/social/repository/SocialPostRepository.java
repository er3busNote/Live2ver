package com.live2ver.web.social.repository;

import com.live2ver.web.social.domain.SocialPost;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SocialPostRepository extends JpaRepository<SocialPost, Long> {
    List<SocialPost> findByPostStatusOrderByPostIdDesc(String status);
}
