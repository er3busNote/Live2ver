package com.live2ver.web.moderation.repository;

import com.live2ver.web.moderation.domain.Sanction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SanctionRepository extends JpaRepository<Sanction, Long> {
    List<Sanction> findByMemberIdOrderBySanctionIdDesc(Long memberId);
}
