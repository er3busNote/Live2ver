package com.live2ver.web.payment.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "PAYMENT_REFUND")
public class PaymentRefund {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "REFUND_ID")
    private Long refundId;

    @Column(name = "REFUND_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String refundUuid;

    @Column(name = "PAYMENT_ID", nullable = false)
    private Long paymentId;

    @Column(name = "REASON", length = 500)
    private String reason;

    @Column(name = "REFUND_AMOUNT", nullable = false)
    private long refundAmount;

    @Column(name = "REFUND_STATUS", nullable = false, length = 20)
    private String refundStatus = "COMPLETED";

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected PaymentRefund() {}

    public PaymentRefund(Long paymentId, String reason, long refundAmount) {
        this.refundUuid = UuidManager.generateUuid();
        this.paymentId = paymentId;
        this.reason = reason;
        this.refundAmount = refundAmount;
        this.refundStatus = "COMPLETED";
        this.createdAt = Instant.now();
    }

    public Long getRefundId() { return refundId; }
    public String getRefundUuid() { return refundUuid; }
    public Long getPaymentId() { return paymentId; }
    public String getReason() { return reason; }
    public long getRefundAmount() { return refundAmount; }
    public String getRefundStatus() { return refundStatus; }
    public Instant getCreatedAt() { return createdAt; }
}
