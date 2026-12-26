package com.live2ver.web.member.repository;

import com.live2ver.web.member.domain.MemberRole;
import com.live2ver.web.member.enums.RoleCode;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberRoleRepository extends JpaRepository<MemberRole, MemberRole.MemberRoleId> {
    List<MemberRole> findByMemberId(Long memberId);
    boolean existsByMemberIdAndRoleCode(Long memberId, RoleCode roleCode);
}
