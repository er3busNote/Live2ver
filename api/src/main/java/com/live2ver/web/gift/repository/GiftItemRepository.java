package com.live2ver.web.gift.repository;

import com.live2ver.web.gift.domain.GiftItem;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftItemRepository extends JpaRepository<GiftItem, Long> {
    List<GiftItem> findByGiftStatusOrderBySortOrderAsc(String status);
}
