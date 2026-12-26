package com.live2ver.web.settlement.service;

import com.live2ver.web.common.event.OutboxService;
import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.creator.domain.Creator;
import com.live2ver.web.creator.service.CreatorService;
import com.live2ver.web.settlement.domain.Settlement;
import com.live2ver.web.settlement.domain.SettlementHistory;
import com.live2ver.web.settlement.dto.CreateSettlementRequest;
import com.live2ver.web.settlement.repository.SettlementHistoryRepository;
import com.live2ver.web.settlement.repository.SettlementRepository;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SettlementService {
    private final SettlementRepository settlementRepository;
    private final SettlementHistoryRepository historyRepository;
    private final CreatorService creatorService;
    private final OutboxService outboxService;

    public SettlementService(
        SettlementRepository settlementRepository,
        SettlementHistoryRepository historyRepository,
        CreatorService creatorService,
        OutboxService outboxService
    ) {
        this.settlementRepository = settlementRepository;
        this.historyRepository = historyRepository;
        this.creatorService = creatorService;
        this.outboxService = outboxService;
    }

    @Transactional
    public Settlement requestSettlement(Long memberId, CreateSettlementRequest request) {
        Creator creator = creatorService.getOrCreateCreatorForUpdate(memberId);
        if (creator.getWithdrawableBalance() < request.amount()) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE, "출금 가능 금액이 부족합니다.");
        }
        // Hold requested amount immediately to prevent duplicate withdrawals (ARCHITECTURE_DESIGN.md 4.6)
        creator.reserveForSettlement(request.amount());
        Settlement settlement = settlementRepository.save(
            new Settlement(creator.getCreatorId(), request.amount(), request.bankAccountInfo()));
        historyRepository.save(new SettlementHistory(
            settlement.getSettlementId(), null, "REQUESTED", memberId, "정산 신청"));
        outboxService.enqueue("SETTLEMENT", settlement.getSettlementUuid(), "SETTLEMENT_REQUESTED", Map.of(
            "settlementUuid", settlement.getSettlementUuid(),
            "creatorId", creator.getCreatorId(),
            "amount", request.amount()
        ));
        return settlement;
    }

    @Transactional
    public Settlement approve(Long adminId, Long settlementId, String note) {
        Settlement settlement = settlementRepository.findById(settlementId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "정산 내역을 찾을 수 없습니다."));
        if (!"REQUESTED".equals(settlement.getSettlementStatus())) {
            throw new BusinessException(ErrorCode.INVALID_STATE_TRANSITION);
        }
        Creator creator = creatorService.getCreatorForUpdateById(settlement.getCreatorId());
        creator.confirmSettlement(settlement.getRequestAmount());
        settlement.approve(note);
        historyRepository.save(new SettlementHistory(settlementId, "REQUESTED", "APPROVED", adminId, note));
        outboxService.enqueue("SETTLEMENT", settlement.getSettlementUuid(), "SETTLEMENT_APPROVED", Map.of(
            "settlementUuid", settlement.getSettlementUuid(),
            "creatorId", creator.getCreatorId(),
            "approvedAmount", settlement.getApprovedAmount()
        ));
        return settlement;
    }

    @Transactional
    public Settlement reject(Long adminId, Long settlementId, String note) {
        Settlement settlement = settlementRepository.findById(settlementId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "정산 내역을 찾을 수 없습니다."));
        if (!"REQUESTED".equals(settlement.getSettlementStatus())) {
            throw new BusinessException(ErrorCode.INVALID_STATE_TRANSITION);
        }
        Creator creator = creatorService.getCreatorForUpdateById(settlement.getCreatorId());
        creator.releaseSettlement(settlement.getRequestAmount());
        settlement.reject(note);
        historyRepository.save(new SettlementHistory(settlementId, "REQUESTED", "REJECTED", adminId, note));
        outboxService.enqueue("SETTLEMENT", settlement.getSettlementUuid(), "SETTLEMENT_REJECTED", Map.of(
            "settlementUuid", settlement.getSettlementUuid(),
            "creatorId", creator.getCreatorId(),
            "reason", note == null ? "" : note
        ));
        return settlement;
    }

    @Transactional
    public List<Settlement> getMySettlements(Long memberId) {
        Creator creator = creatorService.getOrCreateCreatorForUpdate(memberId);
        return settlementRepository.findByCreatorIdOrderBySettlementIdDesc(creator.getCreatorId());
    }

    @Transactional(readOnly = true)
    public List<Settlement> listAll() {
        return settlementRepository.findAllByOrderBySettlementIdDesc();
    }
}
