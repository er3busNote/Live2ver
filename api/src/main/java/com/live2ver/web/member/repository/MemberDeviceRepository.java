package com.live2ver.web.member.repository;

import com.live2ver.web.member.domain.MemberDevice;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MemberDeviceRepository extends JpaRepository<MemberDevice, Long> {
    Optional<MemberDevice> findByMemberIdAndDeviceUuid(Long memberId, String deviceUuid);
    List<MemberDevice> findByMemberId(Long memberId);
}
