package com.live2ver.web.moderation.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "SANCTION")
public class Sanction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "SANCTION_ID")
    private Long sanctionId;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "SANCTION_TYPE", nullable = false, length = 30)
    private String sanctionType;

    @Column(name = "REASON", nullable = false, length = 500)
    private String reason;

    @Column(name = "REPORT_ID")
    private Long reportId;

    @Column(name = "CREATED_BY", nullable = false)
    private Long createdBy;

    @Column(name = "EXPIRES_AT")
    private Instant expiresAt;

    @Column(name = "REVOKED_AT")
    private Instant revokedAt;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected Sanction() {}

    public Sanction(Long memberId, String sanctionType, String reason, Long reportId, Long createdBy, Instant expiresAt) {
        this.memberId = memberId;
        this.sanctionType = sanctionType.toUpperCase();
        this.reason = reason;
        this.reportId = reportId;
        this.createdBy = createdBy;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
    }

    public void revoke() {
        this.revokedAt = Instant.now();
    }

    public Long getSanctionId() { return sanctionId; }
    public Long getMemberId() { return memberId; }
    public String getSanctionType() { return sanctionType; }
    public String getReason() { return reason; }
    public Long getReportId() { return reportId; }
    public Long getCreatedBy() { return createdBy; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
    public Instant getCreatedAt() { return createdAt; }
}
