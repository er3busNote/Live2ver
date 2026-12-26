package com.live2ver.web.moderation.repository;

import com.live2ver.web.moderation.domain.Report;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReportRepository extends JpaRepository<Report, Long> {
    List<Report> findAllByOrderByReportIdDesc();
    List<Report> findByReportStatusOrderByReportIdDesc(String status);
}
