package com.live2ver.web.payment.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "PAYMENT")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PAYMENT_ID")
    private Long paymentId;

    @Column(name = "ORDER_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String orderUuid;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "PRODUCT_ID")
    private Long productId;

    @Column(name = "PROVIDER", nullable = false, length = 30)
    private String provider;

    @Column(name = "PROVIDER_TRANSACTION_ID", length = 150)
    private String providerTransactionId;

    @Column(name = "AMOUNT", nullable = false)
    private long amount;

    @Column(name = "COIN_AMOUNT", nullable = false)
    private long coinAmount;

    @Column(name = "CURRENCY_CODE", nullable = false, length = 10)
    private String currencyCode;

    @Column(name = "PAYMENT_STATUS", nullable = false, length = 20)
    private String paymentStatus;

    @Column(name = "APPROVED_AT")
    private Instant approvedAt;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected Payment() {}

    public Payment(Long memberId, Long productId, String provider, long amount, long coinAmount, String currencyCode) {
        this.orderUuid = UuidManager.generateUuid();
        this.memberId = memberId;
        this.productId = productId;
        this.provider = provider;
        this.amount = amount;
        this.coinAmount = coinAmount;
        this.currencyCode = currencyCode;
        this.paymentStatus = "PENDING";
        this.createdAt = Instant.now();
    }

    public void approve(String providerTransactionId) {
        this.providerTransactionId = providerTransactionId;
        this.paymentStatus = "APPROVED";
        this.approvedAt = Instant.now();
    }

    public void markRefunded() {
        this.paymentStatus = "REFUNDED";
    }

    public Long getPaymentId() { return paymentId; }
    public String getOrderUuid() { return orderUuid; }
    public Long getMemberId() { return memberId; }
    public Long getProductId() { return productId; }
    public String getProvider() { return provider; }
    public String getProviderTransactionId() { return providerTransactionId; }
    public long getAmount() { return amount; }
    public long getCoinAmount() { return coinAmount; }
    public String getCurrencyCode() { return currencyCode; }
    public String getPaymentStatus() { return paymentStatus; }
    public Instant getApprovedAt() { return approvedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
