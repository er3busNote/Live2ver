package com.live2ver.web.wallet.repository;

import com.live2ver.web.wallet.domain.WalletLedger;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface WalletLedgerRepository extends JpaRepository<WalletLedger, Long> {
    Optional<WalletLedger> findByMemberIdAndIdempotencyKey(Long memberId, String idempotencyKey);
    List<WalletLedger> findByMemberIdOrderByLedgerIdDesc(Long memberId, Pageable pageable);
}
