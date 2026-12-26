package com.live2ver.web.moderation.service;

import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.member.enums.MemberStatus;
import com.live2ver.web.member.service.MemberService;
import com.live2ver.web.moderation.domain.Report;
import com.live2ver.web.moderation.domain.Sanction;
import com.live2ver.web.moderation.dto.CreateReportRequest;
import com.live2ver.web.moderation.repository.ReportRepository;
import com.live2ver.web.moderation.repository.SanctionRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ModerationService {
    private final ReportRepository reportRepository;
    private final SanctionRepository sanctionRepository;
    private final MemberService memberService;

    public ModerationService(ReportRepository reportRepository, SanctionRepository sanctionRepository, MemberService memberService) {
        this.reportRepository = reportRepository;
        this.sanctionRepository = sanctionRepository;
        this.memberService = memberService;
    }

    @Transactional
    public Report createReport(Long reporterId, CreateReportRequest request) {
        return reportRepository.save(new Report(
            reporterId, request.targetType(), request.targetId(), request.reasonCode(), request.description()));
    }

    @Transactional(readOnly = true)
    public List<Report> listReports(String status) {
        return (status == null || status.isBlank())
            ? reportRepository.findAllByOrderByReportIdDesc()
            : reportRepository.findByReportStatusOrderByReportIdDesc(status.toUpperCase());
    }

    @Transactional
    public Report resolveReport(Long reviewerId, Long reportId, String status, String note) {
        Report report = reportRepository.findById(reportId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "신고 내역을 찾을 수 없습니다."));
        report.resolve(reviewerId, status.toUpperCase(), note);
        return report;
    }

    @Transactional
    public Sanction applySanction(Long adminId, Long memberId, String sanctionType, String reason,
                                  Long reportId, Long durationDays) {
        Instant expiresAt = durationDays == null ? null : Instant.now().plus(durationDays, ChronoUnit.DAYS);
        Sanction sanction = sanctionRepository.save(
            new Sanction(memberId, sanctionType, reason, reportId, adminId, expiresAt));
        if ("SUSPEND".equalsIgnoreCase(sanctionType) || "BAN".equalsIgnoreCase(sanctionType)) {
            memberService.changeStatus(memberId, MemberStatus.SUSPENDED);
        }
        return sanction;
    }
}
