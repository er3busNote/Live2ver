package com.live2ver.web.creator.repository;

import com.live2ver.web.creator.domain.Creator;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CreatorRepository extends JpaRepository<Creator, Long> {
    Optional<Creator> findByMemberId(Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Creator c WHERE c.memberId = :memberId")
    Optional<Creator> findForUpdateByMemberId(@Param("memberId") Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Creator c WHERE c.creatorId = :creatorId")
    Optional<Creator> findForUpdateByCreatorId(@Param("creatorId") Long creatorId);
}
