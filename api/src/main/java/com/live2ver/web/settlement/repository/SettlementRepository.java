package com.live2ver.web.settlement.repository;

import com.live2ver.web.settlement.domain.Settlement;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SettlementRepository extends JpaRepository<Settlement, Long> {
    List<Settlement> findByCreatorIdOrderBySettlementIdDesc(Long creatorId);
    List<Settlement> findAllByOrderBySettlementIdDesc();
}
