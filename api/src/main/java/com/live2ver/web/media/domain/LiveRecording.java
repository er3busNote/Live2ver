package com.live2ver.web.media.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "LIVE_RECORDING")
public class LiveRecording {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "RECORDING_ID")
    private Long recordingId;

    @Column(name = "RECORDING_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String recordingUuid;

    @Column(name = "SESSION_ID", nullable = false)
    private Long sessionId;

    @Column(name = "PROVIDER_EGRESS_ID", length = 150)
    private String providerEgressId;

    @Column(name = "RECORDING_STATUS", nullable = false, length = 20)
    private String recordingStatus = "RECORDING";

    @Column(name = "OUTPUT_URL", length = 1000)
    private String outputUrl;

    @Column(name = "STARTED_AT", nullable = false)
    private Instant startedAt;

    @Column(name = "STOPPED_AT")
    private Instant stoppedAt;

    protected LiveRecording() {}

    public LiveRecording(Long sessionId, String providerEgressId, String outputUrl) {
        this.recordingUuid = UuidManager.generateUuid();
        this.sessionId = sessionId;
        this.providerEgressId = providerEgressId;
        this.outputUrl = outputUrl;
        this.recordingStatus = "RECORDING";
        this.startedAt = Instant.now();
    }

    public void stop(String outputUrl) {
        this.recordingStatus = "COMPLETED";
        if (outputUrl != null) this.outputUrl = outputUrl;
        this.stoppedAt = Instant.now();
    }

    public Long getRecordingId() { return recordingId; }
    public String getRecordingUuid() { return recordingUuid; }
    public Long getSessionId() { return sessionId; }
    public String getProviderEgressId() { return providerEgressId; }
    public String getRecordingStatus() { return recordingStatus; }
    public String getOutputUrl() { return outputUrl; }
    public Instant getStartedAt() { return startedAt; }
    public Instant getStoppedAt() { return stoppedAt; }
}
