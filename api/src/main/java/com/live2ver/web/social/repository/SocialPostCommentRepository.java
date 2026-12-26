package com.live2ver.web.social.repository;

import com.live2ver.web.social.domain.SocialPostComment;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SocialPostCommentRepository extends JpaRepository<SocialPostComment, Long> {
    List<SocialPostComment> findByPostIdOrderByCommentIdAsc(Long postId);
}
