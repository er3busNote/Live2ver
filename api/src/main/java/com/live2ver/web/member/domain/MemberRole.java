package com.live2ver.web.member.domain;

import com.live2ver.web.member.enums.RoleCode;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;

@Entity
@Table(name = "MEMBER_ROLE")
@IdClass(MemberRole.MemberRoleId.class)
public class MemberRole {
    @Id
    @Column(name = "MEMBER_ID")
    private Long memberId;

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "ROLE_CODE", length = 30)
    private RoleCode roleCode;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected MemberRole() {}

    public MemberRole(Long memberId, RoleCode roleCode) {
        this.memberId = memberId;
        this.roleCode = roleCode;
        this.createdAt = Instant.now();
    }

    public Long getMemberId() { return memberId; }
    public RoleCode getRoleCode() { return roleCode; }
    public Instant getCreatedAt() { return createdAt; }

    public static class MemberRoleId implements Serializable {
        private Long memberId;
        private RoleCode roleCode;

        public MemberRoleId() {}
        public MemberRoleId(Long memberId, RoleCode roleCode) {
            this.memberId = memberId;
            this.roleCode = roleCode;
        }
        @Override public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MemberRoleId that)) return false;
            return Objects.equals(memberId, that.memberId) && roleCode == that.roleCode;
        }
        @Override public int hashCode() { return Objects.hash(memberId, roleCode); }
    }
}
