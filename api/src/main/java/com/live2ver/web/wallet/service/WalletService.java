package com.live2ver.web.wallet.service;

import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.wallet.domain.Wallet;
import com.live2ver.web.wallet.domain.WalletLedger;
import com.live2ver.web.wallet.enums.CurrencyType;
import com.live2ver.web.wallet.enums.TransactionType;
import com.live2ver.web.wallet.repository.WalletLedgerRepository;
import com.live2ver.web.wallet.repository.WalletRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalletService {
    private final WalletRepository walletRepository;
    private final WalletLedgerRepository ledgerRepository;

    public WalletService(WalletRepository walletRepository, WalletLedgerRepository ledgerRepository) {
        this.walletRepository = walletRepository;
        this.ledgerRepository = ledgerRepository;
    }

    @Transactional
    public Wallet getOrCreateWallet(Long memberId, CurrencyType currencyType) {
        return walletRepository.findByMemberIdAndCurrencyType(memberId, currencyType)
            .orElseGet(() -> walletRepository.save(new Wallet(memberId, currencyType)));
    }

    @Transactional
    public WalletLedger credit(
        Long memberId,
        CurrencyType currencyType,
        long amount,
        TransactionType type,
        String idempotencyKey,
        String referenceType,
        String referenceId
    ) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "금액은 0보다 커야 합니다.");
        }
        Optional<WalletLedger> existing = ledgerRepository.findByMemberIdAndIdempotencyKey(memberId, idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        Wallet wallet = lockOrCreateWallet(memberId, currencyType);
        long before = wallet.getBalance();
        long after = wallet.credit(amount);
        return ledgerRepository.save(new WalletLedger(
            idempotencyKey, memberId, currencyType, type, amount, before, after, referenceType, referenceId));
    }

    @Transactional
    public WalletLedger debit(
        Long memberId,
        CurrencyType currencyType,
        long amount,
        TransactionType type,
        String idempotencyKey,
        String referenceType,
        String referenceId
    ) {
        if (amount <= 0) {
            throw new BusinessException(ErrorCode.INVALID_INPUT, "금액은 0보다 커야 합니다.");
        }
        Optional<WalletLedger> existing = ledgerRepository.findByMemberIdAndIdempotencyKey(memberId, idempotencyKey);
        if (existing.isPresent()) {
            return existing.get();
        }
        Wallet wallet = lockOrCreateWallet(memberId, currencyType);
        if (wallet.getBalance() < amount) {
            throw new BusinessException(ErrorCode.INSUFFICIENT_BALANCE);
        }
        long before = wallet.getBalance();
        long after = wallet.debit(amount);
        return ledgerRepository.save(new WalletLedger(
            idempotencyKey, memberId, currencyType, type, -amount, before, after, referenceType, referenceId));
    }

    @Transactional(readOnly = true)
    public List<Wallet> getWallets(Long memberId) {
        return walletRepository.findByMemberId(memberId);
    }

    @Transactional(readOnly = true)
    public List<WalletLedger> getLedger(Long memberId, int limit) {
        return ledgerRepository.findByMemberIdOrderByLedgerIdDesc(memberId, PageRequest.of(0, Math.min(Math.max(limit, 1), 200)));
    }

    private Wallet lockOrCreateWallet(Long memberId, CurrencyType currencyType) {
        return walletRepository.findForUpdate(memberId, currencyType)
            .orElseGet(() -> {
                walletRepository.saveAndFlush(new Wallet(memberId, currencyType));
                return walletRepository.findForUpdate(memberId, currencyType)
                    .orElseThrow(() -> new BusinessException(ErrorCode.INTERNAL_SERVER_ERROR));
            });
    }
}
