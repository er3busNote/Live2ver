package com.live2ver.web.gift.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "GIFT_SEND")
public class GiftSend {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SEND_ID")
    private Long sendId;

    @Column(name = "SEND_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String sendUuid;

    @Column(name = "IDEMPOTENCY_KEY", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "SESSION_ID", nullable = false)
    private Long sessionId;

    @Column(name = "SENDER_ID", nullable = false)
    private Long senderId;

    @Column(name = "RECEIVER_ID", nullable = false)
    private Long receiverId;

    @Column(name = "GIFT_ID", nullable = false)
    private Long giftId;

    @Column(name = "QUANTITY", nullable = false)
    private int quantity;

    @Column(name = "TOTAL_AMOUNT", nullable = false)
    private long totalAmount;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected GiftSend() {}

    public GiftSend(String idempotencyKey, Long sessionId, Long senderId, Long receiverId,
                    Long giftId, int quantity, long totalAmount) {
        this.sendUuid = UuidManager.generateUuid();
        this.idempotencyKey = idempotencyKey;
        this.sessionId = sessionId;
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.giftId = giftId;
        this.quantity = quantity;
        this.totalAmount = totalAmount;
        this.createdAt = Instant.now();
    }

    public Long getSendId() { return sendId; }
    public String getSendUuid() { return sendUuid; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Long getSessionId() { return sessionId; }
    public Long getSenderId() { return senderId; }
    public Long getReceiverId() { return receiverId; }
    public Long getGiftId() { return giftId; }
    public int getQuantity() { return quantity; }
    public long getTotalAmount() { return totalAmount; }
    public Instant getCreatedAt() { return createdAt; }
}
