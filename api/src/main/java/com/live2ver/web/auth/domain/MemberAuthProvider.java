package com.live2ver.web.auth.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "MEMBER_AUTH_PROVIDER")
public class MemberAuthProvider {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PROVIDER_ID")
    private Long providerId;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "PROVIDER", nullable = false, length = 30)
    private String provider;

    @Column(name = "PROVIDER_USER_ID", nullable = false, length = 200)
    private String providerUserId;

    @Column(name = "PROVIDER_EMAIL", length = 200)
    private String providerEmail;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected MemberAuthProvider() {}

    public MemberAuthProvider(Long memberId, String provider, String providerUserId, String providerEmail) {
        this.memberId = memberId;
        this.provider = provider;
        this.providerUserId = providerUserId;
        this.providerEmail = providerEmail;
        this.createdAt = Instant.now();
    }

    public Long getProviderId() { return providerId; }
    public Long getMemberId() { return memberId; }
    public String getProvider() { return provider; }
    public String getProviderUserId() { return providerUserId; }
    public String getProviderEmail() { return providerEmail; }
}
