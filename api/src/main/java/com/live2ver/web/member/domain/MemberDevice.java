package com.live2ver.web.member.domain;

import com.live2ver.web.member.enums.DeviceType;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "MEMBER_DEVICE")
public class MemberDevice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "DEVICE_ID")
    private Long deviceId;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Column(name = "DEVICE_UUID", nullable = false, length = 100)
    private String deviceUuid;

    @Enumerated(EnumType.STRING)
    @Column(name = "DEVICE_TYPE", nullable = false, length = 20)
    private DeviceType deviceType;

    @Column(name = "PUSH_TOKEN", length = 500)
    private String pushToken;

    @Column(name = "LAST_LOGIN_AT")
    private Instant lastLoginAt;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected MemberDevice() {}

    public MemberDevice(Long memberId, String deviceUuid, DeviceType deviceType, String pushToken) {
        this.memberId = memberId;
        this.deviceUuid = deviceUuid;
        this.deviceType = deviceType;
        this.pushToken = pushToken;
        this.lastLoginAt = Instant.now();
        this.createdAt = this.lastLoginAt;
    }

    public void updateLogin(DeviceType deviceType, String pushToken) {
        if (deviceType != null) this.deviceType = deviceType;
        if (pushToken != null) this.pushToken = pushToken;
        this.lastLoginAt = Instant.now();
    }

    public Long getDeviceId() { return deviceId; }
    public Long getMemberId() { return memberId; }
    public String getDeviceUuid() { return deviceUuid; }
    public DeviceType getDeviceType() { return deviceType; }
    public String getPushToken() { return pushToken; }
    public Instant getLastLoginAt() { return lastLoginAt; }
    public Instant getCreatedAt() { return createdAt; }
}
