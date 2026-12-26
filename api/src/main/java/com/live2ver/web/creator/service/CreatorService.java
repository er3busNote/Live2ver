package com.live2ver.web.creator.service;

import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.creator.domain.Creator;
import com.live2ver.web.creator.domain.CreatorEarning;
import com.live2ver.web.creator.repository.CreatorEarningRepository;
import com.live2ver.web.creator.repository.CreatorRepository;
import com.live2ver.web.member.enums.RoleCode;
import com.live2ver.web.member.service.MemberService;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CreatorService {
    private final CreatorRepository creatorRepository;
    private final CreatorEarningRepository earningRepository;
    private final MemberService memberService;
    private final double platformFeeRate;

    public CreatorService(
        CreatorRepository creatorRepository,
        CreatorEarningRepository earningRepository,
        MemberService memberService,
        @Value("${app.creator.platform-fee-rate:0.30}") double platformFeeRate
    ) {
        this.creatorRepository = creatorRepository;
        this.earningRepository = earningRepository;
        this.memberService = memberService;
        this.platformFeeRate = platformFeeRate;
    }

    @Transactional
    public Creator getOrCreateCreatorForUpdate(Long memberId) {
        return creatorRepository.findForUpdateByMemberId(memberId)
            .orElseGet(() -> {
                Creator created = creatorRepository.saveAndFlush(new Creator(memberId));
                memberService.grantRole(memberId, RoleCode.CREATOR);
                return creatorRepository.findForUpdateByCreatorId(created.getCreatorId())
                    .orElse(created);
            });
    }

    @Transactional
    public Creator getCreatorForUpdateById(Long creatorId) {
        return creatorRepository.findForUpdateByCreatorId(creatorId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "크리에이터를 찾을 수 없습니다."));
    }

    @Transactional
    public CreatorEarning accrueEarning(Long receiverMemberId, Long sessionId, String sourceType, String sourceId, long grossAmount) {
        var existing = earningRepository.findBySourceTypeAndSourceId(sourceType, sourceId);
        if (existing.isPresent()) {
            return existing.get();
        }
        Creator creator = getOrCreateCreatorForUpdate(receiverMemberId);
        long platformFee = Math.round(grossAmount * platformFeeRate);
        long netAmount = grossAmount - platformFee;
        creator.addEarning(netAmount);
        return earningRepository.save(new CreatorEarning(
            creator.getCreatorId(), sessionId, sourceType, sourceId, grossAmount, platformFee, netAmount));
    }

    @Transactional
    public List<CreatorEarning> getMyEarnings(Long memberId) {
        Creator creator = getOrCreateCreatorForUpdate(memberId);
        return earningRepository.findByCreatorIdOrderByEarningIdDesc(creator.getCreatorId());
    }

    @Transactional
    public Map<String, Object> getDashboard(Long memberId) {
        Creator creator = getOrCreateCreatorForUpdate(memberId);
        List<CreatorEarning> earnings = earningRepository.findByCreatorIdOrderByEarningIdDesc(creator.getCreatorId());
        long totalGross = earnings.stream().mapToLong(CreatorEarning::getGrossAmount).sum();
        long totalNet = earnings.stream().mapToLong(CreatorEarning::getNetAmount).sum();
        return Map.of(
            "creatorId", creator.getCreatorId(),
            "creatorLevel", creator.getCreatorLevel(),
            "creatorStatus", creator.getCreatorStatus(),
            "withdrawableBalance", creator.getWithdrawableBalance(),
            "reservedBalance", creator.getReservedBalance(),
            "totalGrossEarnings", totalGross,
            "totalNetEarnings", totalNet,
            "earningCount", earnings.size()
        );
    }
}
