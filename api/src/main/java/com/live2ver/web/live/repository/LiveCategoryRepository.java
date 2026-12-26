package com.live2ver.web.live.repository;

import com.live2ver.web.live.domain.LiveCategory;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LiveCategoryRepository extends JpaRepository<LiveCategory, Long> {
    List<LiveCategory> findByActiveTrueOrderBySortOrderAsc();
}
