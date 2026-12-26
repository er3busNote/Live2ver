package com.live2ver.web.member.domain;

import com.live2ver.web.common.util.UuidManager;
import com.live2ver.web.member.enums.MemberStatus;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "MEMBER")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "MEMBER_ID")
    private Long memberId;

    @Column(name = "MEMBER_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String memberUuid;

    @Column(name = "EMAIL", unique = true, length = 200)
    private String email;

    @Column(name = "PASSWORD_HASH", length = 255)
    private String passwordHash;

    @Column(name = "NICKNAME", nullable = false, unique = true, length = 50)
    private String nickname;

    @Column(name = "BIO", length = 500)
    private String bio;

    @Column(name = "PROFILE_IMAGE", length = 1000)
    private String profileImage;

    @Column(name = "PHONE_NUMBER", length = 30)
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "MEMBER_STATUS", nullable = false, length = 20)
    private MemberStatus memberStatus = MemberStatus.ACTIVE;

    @Column(name = "COUNTRY_CODE", length = 10)
    private String countryCode;

    @Column(name = "LANGUAGE_CODE", length = 10)
    private String languageCode = "ko";

    @Column(name = "EMAIL_VERIFIED", nullable = false)
    private boolean emailVerified = false;

    @Column(name = "PHONE_VERIFIED", nullable = false)
    private boolean phoneVerified = false;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    @Column(name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    @Column(name = "DELETED_AT")
    private Instant deletedAt;

    protected Member() {}

    public Member(String email, String passwordHash, String nickname, String countryCode, String languageCode) {
        this.memberUuid = UuidManager.generateUuid();
        this.email = email;
        this.passwordHash = passwordHash;
        this.nickname = nickname;
        this.countryCode = countryCode;
        this.languageCode = languageCode == null ? "ko" : languageCode;
        this.memberStatus = MemberStatus.ACTIVE;
        this.createdAt = Instant.now();
        this.updatedAt = this.createdAt;
    }

    @PrePersist
    void onCreate() {
        if (this.memberUuid == null) this.memberUuid = UuidManager.generateUuid();
        Instant now = Instant.now();
        if (this.createdAt == null) this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public void updateProfile(String nickname, String bio, String profileImage, String languageCode) {
        if (nickname != null && !nickname.isBlank()) this.nickname = nickname;
        if (bio != null) this.bio = bio;
        if (profileImage != null) this.profileImage = profileImage;
        if (languageCode != null && !languageCode.isBlank()) this.languageCode = languageCode;
    }

    public void verifyEmail() { this.emailVerified = true; }
    public void verifyPhone(String phoneNumber) { this.phoneNumber = phoneNumber; this.phoneVerified = true; }
    public void changeStatus(MemberStatus status) { this.memberStatus = status; }

    public Long getMemberId() { return memberId; }
    public String getMemberUuid() { return memberUuid; }
    public String getEmail() { return email; }
    public String getPasswordHash() { return passwordHash; }
    public String getNickname() { return nickname; }
    public String getBio() { return bio; }
    public String getProfileImage() { return profileImage; }
    public String getPhoneNumber() { return phoneNumber; }
    public MemberStatus getMemberStatus() { return memberStatus; }
    public String getCountryCode() { return countryCode; }
    public String getLanguageCode() { return languageCode; }
    public boolean isEmailVerified() { return emailVerified; }
    public boolean isPhoneVerified() { return phoneVerified; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
