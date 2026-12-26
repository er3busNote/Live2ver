package com.live2ver.web.creator.repository;

import com.live2ver.web.creator.domain.CreatorEarning;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreatorEarningRepository extends JpaRepository<CreatorEarning, Long> {
    List<CreatorEarning> findByCreatorIdOrderByEarningIdDesc(Long creatorId);
    Optional<CreatorEarning> findBySourceTypeAndSourceId(String sourceType, String sourceId);
}
