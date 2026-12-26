package com.live2ver.web.wallet.repository;

import com.live2ver.web.wallet.domain.Wallet;
import com.live2ver.web.wallet.enums.CurrencyType;
import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface WalletRepository extends JpaRepository<Wallet, Long> {
    Optional<Wallet> findByMemberIdAndCurrencyType(Long memberId, CurrencyType currencyType);
    List<Wallet> findByMemberId(Long memberId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM Wallet w WHERE w.memberId = :memberId AND w.currencyType = :currencyType")
    Optional<Wallet> findForUpdate(@Param("memberId") Long memberId, @Param("currencyType") CurrencyType currencyType);
}
