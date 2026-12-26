package com.live2ver.web.creator.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "CREATOR")
public class Creator {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CREATOR_ID")
    private Long creatorId;

    @Column(name = "MEMBER_ID", nullable = false, unique = true)
    private Long memberId;

    @Column(name = "CREATOR_STATUS", nullable = false, length = 20)
    private String creatorStatus = "ACTIVE";

    @Column(name = "CREATOR_LEVEL", nullable = false)
    private int creatorLevel = 1;

    @Column(name = "CONTRACT_TYPE", length = 30)
    private String contractType = "STANDARD";

    @Column(name = "WITHDRAWABLE_BALANCE", nullable = false)
    private long withdrawableBalance = 0L;

    @Column(name = "RESERVED_BALANCE", nullable = false)
    private long reservedBalance = 0L;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected Creator() {}

    public Creator(Long memberId) {
        this.memberId = memberId;
        this.creatorStatus = "ACTIVE";
        this.creatorLevel = 1;
        this.contractType = "STANDARD";
        this.withdrawableBalance = 0L;
        this.reservedBalance = 0L;
        this.createdAt = Instant.now();
    }

    public void addEarning(long netAmount) {
        this.withdrawableBalance += netAmount;
    }

    public void reserveForSettlement(long amount) {
        if (amount <= 0 || this.withdrawableBalance < amount) {
            throw new IllegalStateException("insufficient withdrawable balance");
        }
        this.withdrawableBalance -= amount;
        this.reservedBalance += amount;
    }

    public void confirmSettlement(long amount) {
        this.reservedBalance = Math.max(0L, this.reservedBalance - amount);
    }

    public void releaseSettlement(long amount) {
        long release = Math.min(amount, this.reservedBalance);
        this.reservedBalance -= release;
        this.withdrawableBalance += release;
    }

    public Long getCreatorId() { return creatorId; }
    public Long getMemberId() { return memberId; }
    public String getCreatorStatus() { return creatorStatus; }
    public int getCreatorLevel() { return creatorLevel; }
    public String getContractType() { return contractType; }
    public long getWithdrawableBalance() { return withdrawableBalance; }
    public long getReservedBalance() { return reservedBalance; }
    public Instant getCreatedAt() { return createdAt; }
}
