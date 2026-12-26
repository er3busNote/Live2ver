package com.live2ver.web.gift.service;

import com.live2ver.web.common.event.OutboxService;
import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.creator.service.CreatorService;
import com.live2ver.web.gift.domain.GiftItem;
import com.live2ver.web.gift.domain.GiftSend;
import com.live2ver.web.gift.dto.SendGiftRequest;
import com.live2ver.web.gift.repository.GiftItemRepository;
import com.live2ver.web.gift.repository.GiftSendRepository;
import com.live2ver.web.live.domain.LiveSession;
import com.live2ver.web.live.enums.SessionStatus;
import com.live2ver.web.live.service.LiveService;
import com.live2ver.web.member.service.MemberService;
import com.live2ver.web.wallet.enums.CurrencyType;
import com.live2ver.web.wallet.enums.TransactionType;
import com.live2ver.web.wallet.service.WalletService;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GiftService {
    private final GiftItemRepository giftItemRepository;
    private final GiftSendRepository giftSendRepository;
    private final LiveService liveService;
    private final MemberService memberService;
    private final WalletService walletService;
    private final CreatorService creatorService;
    private final OutboxService outboxService;

    public GiftService(
        GiftItemRepository giftItemRepository,
        GiftSendRepository giftSendRepository,
        LiveService liveService,
        MemberService memberService,
        WalletService walletService,
        CreatorService creatorService,
        OutboxService outboxService
    ) {
        this.giftItemRepository = giftItemRepository;
        this.giftSendRepository = giftSendRepository;
        this.liveService = liveService;
        this.memberService = memberService;
        this.walletService = walletService;
        this.creatorService = creatorService;
        this.outboxService = outboxService;
    }

    @Transactional(readOnly = true)
    public List<GiftItem> listGifts() {
        return giftItemRepository.findByGiftStatusOrderBySortOrderAsc("ACTIVE");
    }

    /**
     * Implements exact ARCHITECTURE_DESIGN.md 5.8 flow inside a single DB transaction:
     * idempotency check -> session active check -> receiver & gift validation ->
     * wallet lock & debit -> ledger append -> creator earning -> gift send record -> outbox event.
     */
    @Transactional
    public GiftSend sendGift(Long senderId, String idempotencyKey, SendGiftRequest request) {
        Optional<GiftSend> existing = giftSendRepository.findBySenderIdAndIdempotencyKey(senderId, idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        LiveSession session = liveService.getSessionEntity(request.sessionId());
        if (session.getSessionStatus() != SessionStatus.LIVE) {
            throw new BusinessException(ErrorCode.LIVE_NOT_ACTIVE);
        }
        memberService.getMemberEntity(request.receiverId());
        GiftItem gift = giftItemRepository.findById(request.giftId())
            .filter(g -> "ACTIVE".equals(g.getGiftStatus()))
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "선물 아이템을 찾을 수 없습니다."));

        long totalAmount = Math.multiplyExact(gift.getGiftPrice(), (long) request.quantity());
        GiftSend send = giftSendRepository.save(new GiftSend(
            idempotencyKey, request.sessionId(), senderId, request.receiverId(),
            gift.getGiftId(), request.quantity(), totalAmount));

        walletService.debit(
            senderId,
            CurrencyType.COIN,
            totalAmount,
            TransactionType.GIFT_SEND,
            "gift:" + idempotencyKey,
            "GIFT_SEND",
            send.getSendUuid()
        );

        creatorService.accrueEarning(
            request.receiverId(),
            request.sessionId(),
            "GIFT_SEND",
            send.getSendUuid(),
            totalAmount
        );

        outboxService.enqueue("GIFT", session.getRoomId(), "GIFT_RECEIVED", Map.of(
            "roomId", session.getRoomId(),
            "sessionId", session.getSessionId(),
            "sendUuid", send.getSendUuid(),
            "senderId", senderId,
            "receiverId", request.receiverId(),
            "giftId", gift.getGiftId(),
            "giftName", gift.getGiftName(),
            "quantity", request.quantity(),
            "totalAmount", totalAmount
        ));

        return send;
    }
}
