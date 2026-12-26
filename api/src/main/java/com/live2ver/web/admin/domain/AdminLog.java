package com.live2ver.web.admin.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "ADMIN_LOG")
public class AdminLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LOG_ID")
    private Long logId;

    @Column(name = "ADMIN_ID", nullable = false)
    private Long adminId;

    @Column(name = "ACTION_TYPE", nullable = false, length = 50)
    private String actionType;

    @Column(name = "TARGET_TYPE", nullable = false, length = 50)
    private String targetType;

    @Column(name = "TARGET_ID", nullable = false, length = 100)
    private String targetId;

    @Column(name = "DETAIL", length = 2000)
    private String detail;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected AdminLog() {}

    public AdminLog(Long adminId, String actionType, String targetType, String targetId, String detail) {
        this.adminId = adminId;
        this.actionType = actionType;
        this.targetType = targetType;
        this.targetId = targetId;
        this.detail = detail;
        this.createdAt = Instant.now();
    }

    public Long getLogId() { return logId; }
    public Long getAdminId() { return adminId; }
    public String getActionType() { return actionType; }
    public String getTargetType() { return targetType; }
    public String getTargetId() { return targetId; }
    public String getDetail() { return detail; }
    public Instant getCreatedAt() { return createdAt; }
}
