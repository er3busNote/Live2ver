package com.live2ver.web.media.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "LIVE_INGRESS")
public class LiveIngress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "INGRESS_ID")
    private Long ingressId;

    @Column(name = "SESSION_ID", nullable = false, unique = true)
    private Long sessionId;

    @Column(name = "PROVIDER_INGRESS_ID", nullable = false, length = 150)
    private String providerIngressId;

    @Column(name = "INGRESS_URL", nullable = false, length = 1000)
    private String ingressUrl;

    @Column(name = "STREAM_KEY", nullable = false, length = 255)
    private String streamKey;

    @Column(name = "INGRESS_STATUS", nullable = false, length = 20)
    private String ingressStatus = "ACTIVE";

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @Column(name = "CLOSED_AT")
    private Instant closedAt;

    protected LiveIngress() {}

    public LiveIngress(Long sessionId, String providerIngressId, String ingressUrl, String streamKey) {
        this.sessionId = sessionId;
        this.providerIngressId = providerIngressId;
        this.ingressUrl = ingressUrl;
        this.streamKey = streamKey;
        this.ingressStatus = "ACTIVE";
        this.createdAt = Instant.now();
    }

    public void close() {
        this.ingressStatus = "CLOSED";
        this.closedAt = Instant.now();
    }

    public Long getIngressId() { return ingressId; }
    public Long getSessionId() { return sessionId; }
    public String getProviderIngressId() { return providerIngressId; }
    public String getIngressUrl() { return ingressUrl; }
    public String getStreamKey() { return streamKey; }
    public String getIngressStatus() { return ingressStatus; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getClosedAt() { return closedAt; }
}
