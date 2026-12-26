package com.live2ver.web.moderation.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "REPORT")
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "REPORT_ID")
    private Long reportId;

    @Column(name = "REPORT_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String reportUuid;

    @Column(name = "REPORTER_ID", nullable = false)
    private Long reporterId;

    @Column(name = "TARGET_TYPE", nullable = false, length = 30)
    private String targetType;

    @Column(name = "TARGET_ID", nullable = false, length = 100)
    private String targetId;

    @Column(name = "REASON_CODE", nullable = false, length = 50)
    private String reasonCode;

    @Column(name = "DESCRIPTION", length = 1000)
    private String description;

    @Column(name = "REPORT_STATUS", nullable = false, length = 20)
    private String reportStatus = "PENDING";

    @Column(name = "REVIEWER_ID")
    private Long reviewerId;

    @Column(name = "RESOLUTION_NOTE", length = 1000)
    private String resolutionNote;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @Column(name = "RESOLVED_AT")
    private Instant resolvedAt;

    protected Report() {}

    public Report(Long reporterId, String targetType, String targetId, String reasonCode, String description) {
        this.reportUuid = UuidManager.generateUuid();
        this.reporterId = reporterId;
        this.targetType = targetType.toUpperCase();
        this.targetId = targetId;
        this.reasonCode = reasonCode.toUpperCase();
        this.description = description;
        this.reportStatus = "PENDING";
        this.createdAt = Instant.now();
    }

    public void resolve(Long reviewerId, String status, String note) {
        this.reviewerId = reviewerId;
        this.reportStatus = status;
        this.resolutionNote = note;
        this.resolvedAt = Instant.now();
    }

    public Long getReportId() { return reportId; }
    public String getReportUuid() { return reportUuid; }
    public Long getReporterId() { return reporterId; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getReasonCode() { return reasonCode; }
    public String getDescription() { return description; }
    public String getReportStatus() { return reportStatus; }
    public Long getReviewerId() { return reviewerId; }
    public String getResolutionNote() { return resolutionNote; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getResolvedAt() { return resolvedAt; }
}
