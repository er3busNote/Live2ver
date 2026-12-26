package com.live2ver.web.creator.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "CREATOR_EARNING")
public class CreatorEarning {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "EARNING_ID")
    private Long earningId;

    @Column(name = "CREATOR_ID", nullable = false)
    private Long creatorId;

    @Column(name = "SESSION_ID")
    private Long sessionId;

    @Column(name = "SOURCE_TYPE", nullable = false, length = 30)
    private String sourceType;

    @Column(name = "SOURCE_ID", nullable = false, length = 100)
    private String sourceId;

    @Column(name = "GROSS_AMOUNT", nullable = false)
    private long grossAmount;

    @Column(name = "PLATFORM_FEE", nullable = false)
    private long platformFee;

    @Column(name = "NET_AMOUNT", nullable = false)
    private long netAmount;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected CreatorEarning() {}

    public CreatorEarning(Long creatorId, Long sessionId, String sourceType, String sourceId,
                          long grossAmount, long platformFee, long netAmount) {
        this.creatorId = creatorId;
        this.sessionId = sessionId;
        this.sourceType = sourceType;
        this.sourceId = sourceId;
        this.grossAmount = grossAmount;
        this.platformFee = platformFee;
        this.netAmount = netAmount;
        this.createdAt = Instant.now();
    }

    public Long getEarningId() { return earningId; }
    public Long getCreatorId() { return creatorId; }
    public Long getSessionId() { return sessionId; }
    public String getSourceType() { return sourceType; }
    public String getSourceId() { return sourceId; }
    public long getGrossAmount() { return grossAmount; }
    public long getPlatformFee() { return platformFee; }
    public long getNetAmount() { return netAmount; }
    public Instant getCreatedAt() { return createdAt; }
}
