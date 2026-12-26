package com.live2ver.web.settlement.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SETTLEMENT")
public class Settlement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SETTLEMENT_ID")
    private Long settlementId;

    @Column(name = "SETTLEMENT_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String settlementUuid;

    @Column(name = "CREATOR_ID", nullable = false)
    private Long creatorId;

    @Column(name = "REQUEST_AMOUNT", nullable = false)
    private long requestAmount;

    @Column(name = "APPROVED_AMOUNT")
    private Long approvedAmount;

    @Column(name = "SETTLEMENT_STATUS", nullable = false, length = 20)
    private String settlementStatus = "REQUESTED";

    @Column(name = "BANK_ACCOUNT_INFO", length = 255)
    private String bankAccountInfo;

    @Column(name = "NOTE", length = 500)
    private String note;

    @Column(name = "REQUESTED_AT", nullable = false)
    private Instant requestedAt;

    @Column(name = "PROCESSED_AT")
    private Instant processedAt;

    protected Settlement() {}

    public Settlement(Long creatorId, long requestAmount, String bankAccountInfo) {
        this.settlementUuid = UuidManager.generateUuid();
        this.creatorId = creatorId;
        this.requestAmount = requestAmount;
        this.settlementStatus = "REQUESTED";
        this.bankAccountInfo = bankAccountInfo;
        this.requestedAt = Instant.now();
    }

    public void approve(String note) {
        this.settlementStatus = "APPROVED";
        this.approvedAmount = this.requestAmount;
        this.note = note;
        this.processedAt = Instant.now();
    }

    public void reject(String note) {
        this.settlementStatus = "REJECTED";
        this.note = note;
        this.processedAt = Instant.now();
    }

    public Long getSettlementId() { return settlementId; }
    public String getSettlementUuid() { return settlementUuid; }
    public Long getCreatorId() { return creatorId; }
    public long getRequestAmount() { return requestAmount; }
    public Long getApprovedAmount() { return approvedAmount; }
    public String getSettlementStatus() { return settlementStatus; }
    public String getBankAccountInfo() { return bankAccountInfo; }
    public String getNote() { return note; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getProcessedAt() { return processedAt; }
}
