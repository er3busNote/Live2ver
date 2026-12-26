package com.live2ver.web.auth.domain;

import com.live2ver.web.common.util.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "REFRESH_TOKEN")
public class RefreshToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "TOKEN_ID")
    private Long tokenId;

    @Column(name = "TOKEN_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String tokenUuid;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "DEVICE_UUID", length = 100)
    private String deviceUuid;

    @Column(name = "TOKEN_HASH", nullable = false, unique = true, length = 255)
    private String tokenHash;

    @Column(name = "EXPIRES_AT", nullable = false)
    private Instant expiresAt;

    @Column(name = "REVOKED_AT")
    private Instant revokedAt;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected RefreshToken() {}

    public RefreshToken(Long memberId, String deviceUuid, String tokenHash, Instant expiresAt) {
        this.tokenUuid = UuidManager.generateUuid();
        this.memberId = memberId;
        this.deviceUuid = deviceUuid;
        this.tokenHash = tokenHash;
        this.expiresAt = expiresAt;
        this.createdAt = Instant.now();
    }

    public void revoke() {
        this.revokedAt = Instant.now();
    }

    public boolean isRevoked() {
        return this.revokedAt != null;
    }

    public boolean isExpired() {
        return this.expiresAt.isBefore(Instant.now());
    }

    public Long getTokenId() { return tokenId; }
    public String getTokenUuid() { return tokenUuid; }
    public Long getMemberId() { return memberId; }
    public String getDeviceUuid() { return deviceUuid; }
    public String getTokenHash() { return tokenHash; }
    public Instant getExpiresAt() { return expiresAt; }
    public Instant getRevokedAt() { return revokedAt; }
}
