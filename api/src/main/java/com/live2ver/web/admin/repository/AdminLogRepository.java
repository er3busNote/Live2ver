package com.live2ver.web.admin.repository;

import com.live2ver.web.admin.domain.AdminLog;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AdminLogRepository extends JpaRepository<AdminLog, Long> {
    List<AdminLog> findTop100ByOrderByLogIdDesc();
}
