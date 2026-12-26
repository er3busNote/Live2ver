package com.live2ver.web.settlement.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SETTLEMENT_HISTORY")
public class SettlementHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "HISTORY_ID")
    private Long historyId;

    @Column(name = "SETTLEMENT_ID", nullable = false)
    private Long settlementId;

    @Column(name = "PREVIOUS_STATUS", length = 20)
    private String previousStatus;

    @Column(name = "NEXT_STATUS", nullable = false, length = 20)
    private String nextStatus;

    @Column(name = "ACTOR_ID")
    private Long actorId;

    @Column(name = "REASON", length = 500)
    private String reason;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected SettlementHistory() {}

    public SettlementHistory(Long settlementId, String previousStatus, String nextStatus, Long actorId, String reason) {
        this.settlementId = settlementId;
        this.previousStatus = previousStatus;
        this.nextStatus = nextStatus;
        this.actorId = actorId;
        this.reason = reason;
        this.createdAt = Instant.now();
    }

    public Long getHistoryId() { return historyId; }
    public Long getSettlementId() { return settlementId; }
    public String getPreviousStatus() { return previousStatus; }
    public String getNextStatus() { return nextStatus; }
    public Long getActorId() { return actorId; }
    public String getReason() { return reason; }
    public Instant getCreatedAt() { return createdAt; }
}
