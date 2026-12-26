package com.live2ver.web.gift.repository;

import com.live2ver.web.gift.domain.GiftSend;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GiftSendRepository extends JpaRepository<GiftSend, Long> {
    Optional<GiftSend> findBySenderIdAndIdempotencyKey(Long senderId, String idempotencyKey);
}
