package com.live2ver.web.admin.service;

import com.live2ver.web.admin.domain.AdminLog;
import com.live2ver.web.admin.repository.AdminLogRepository;
import com.live2ver.web.common.event.OutboxEventRepository;
import com.live2ver.web.common.event.OutboxEventStatus;
import com.live2ver.web.live.dto.LiveRoomResponse;
import com.live2ver.web.live.service.LiveService;
import com.live2ver.web.member.dto.MemberResponse;
import com.live2ver.web.member.service.MemberService;
import com.live2ver.web.moderation.domain.Report;
import com.live2ver.web.moderation.domain.Sanction;
import com.live2ver.web.moderation.service.ModerationService;
import com.live2ver.web.settlement.domain.Settlement;
import com.live2ver.web.settlement.service.SettlementService;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminService {
    private final AdminLogRepository adminLogRepository;
    private final MemberService memberService;
    private final LiveService liveService;
    private final ModerationService moderationService;
    private final SettlementService settlementService;
    private final OutboxEventRepository outboxEventRepository;

    public AdminService(
        AdminLogRepository adminLogRepository,
        MemberService memberService,
        LiveService liveService,
        ModerationService moderationService,
        SettlementService settlementService,
        OutboxEventRepository outboxEventRepository
    ) {
        this.adminLogRepository = adminLogRepository;
        this.memberService = memberService;
        this.liveService = liveService;
        this.moderationService = moderationService;
        this.settlementService = settlementService;
        this.outboxEventRepository = outboxEventRepository;
    }

    @Transactional(readOnly = true)
    public List<MemberResponse> listMembers() {
        return memberService.listAllMembers();
    }

    @Transactional(readOnly = true)
    public List<LiveRoomResponse> listLiveRooms() {
        return liveService.listRooms(null, null);
    }

    @Transactional
    public LiveRoomResponse forceEndLive(Long adminId, Long roomId, String reason) {
        LiveRoomResponse result = liveService.endLive(adminId, roomId, true);
        adminLogRepository.save(new AdminLog(adminId, "FORCE_END_LIVE", "LIVE_ROOM", String.valueOf(roomId), reason));
        return result;
    }

    @Transactional(readOnly = true)
    public List<Report> listReports(String status) {
        return moderationService.listReports(status);
    }

    @Transactional
    public Report resolveReport(Long adminId, Long reportId, String status, String note) {
        Report report = moderationService.resolveReport(adminId, reportId, status, note);
        adminLogRepository.save(new AdminLog(adminId, "RESOLVE_REPORT", "REPORT", String.valueOf(reportId), note));
        return report;
    }

    @Transactional
    public Sanction sanctionMember(Long adminId, Long memberId, String type, String reason,
                                   Long reportId, Long durationDays) {
        Sanction sanction = moderationService.applySanction(adminId, memberId, type, reason, reportId, durationDays);
        adminLogRepository.save(new AdminLog(adminId, "SANCTION_" + type.toUpperCase(),
            "MEMBER", String.valueOf(memberId), reason));
        return sanction;
    }

    @Transactional(readOnly = true)
    public List<Settlement> listSettlements() {
        return settlementService.listAll();
    }

    @Transactional
    public Settlement approveSettlement(Long adminId, Long settlementId, String note) {
        Settlement settlement = settlementService.approve(adminId, settlementId, note);
        adminLogRepository.save(new AdminLog(adminId, "APPROVE_SETTLEMENT",
            "SETTLEMENT", String.valueOf(settlementId), note));
        return settlement;
    }

    @Transactional
    public Settlement rejectSettlement(Long adminId, Long settlementId, String note) {
        Settlement settlement = settlementService.reject(adminId, settlementId, note);
        adminLogRepository.save(new AdminLog(adminId, "REJECT_SETTLEMENT",
            "SETTLEMENT", String.valueOf(settlementId), note));
        return settlement;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getOutboxStats() {
        return Map.of(
            "pending", outboxEventRepository.countByPublishStatus(OutboxEventStatus.PENDING),
            "published", outboxEventRepository.countByPublishStatus(OutboxEventStatus.PUBLISHED),
            "failed", outboxEventRepository.countByPublishStatus(OutboxEventStatus.FAILED)
        );
    }

    @Transactional(readOnly = true)
    public List<AdminLog> listLogs() {
        return adminLogRepository.findTop100ByOrderByLogIdDesc();
    }
}
