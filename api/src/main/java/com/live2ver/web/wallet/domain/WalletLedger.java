package com.live2ver.web.wallet.domain;

import com.live2ver.web.common.util.UuidManager;
import com.live2ver.web.wallet.enums.CurrencyType;
import com.live2ver.web.wallet.enums.TransactionType;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "WALLET_LEDGER")
public class WalletLedger {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "LEDGER_ID")
    private Long ledgerId;

    @Column(name = "TRANSACTION_UUID", nullable = false, unique = true, length = 36, columnDefinition = "CHAR(36)")
    private String transactionUuid;

    @Column(name = "IDEMPOTENCY_KEY", nullable = false, length = 100)
    private String idempotencyKey;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(name = "CURRENCY_TYPE", nullable = false, length = 20)
    private CurrencyType currencyType;

    @Enumerated(EnumType.STRING)
    @Column(name = "TRANSACTION_TYPE", nullable = false, length = 30)
    private TransactionType transactionType;

    @Column(name = "AMOUNT", nullable = false)
    private long amount;

    @Column(name = "BALANCE_BEFORE", nullable = false)
    private long balanceBefore;

    @Column(name = "BALANCE_AFTER", nullable = false)
    private long balanceAfter;

    @Column(name = "REFERENCE_TYPE", length = 30)
    private String referenceType;

    @Column(name = "REFERENCE_ID", length = 100)
    private String referenceId;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected WalletLedger() {}

    public WalletLedger(
        String idempotencyKey,
        Long memberId,
        CurrencyType currencyType,
        TransactionType transactionType,
        long amount,
        long balanceBefore,
        long balanceAfter,
        String referenceType,
        String referenceId
    ) {
        this.transactionUuid = UuidManager.generateUuid();
        this.idempotencyKey = idempotencyKey;
        this.memberId = memberId;
        this.currencyType = currencyType;
        this.transactionType = transactionType;
        this.amount = amount;
        this.balanceBefore = balanceBefore;
        this.balanceAfter = balanceAfter;
        this.referenceType = referenceType;
        this.referenceId = referenceId;
        this.createdAt = Instant.now();
    }

    public Long getLedgerId() { return ledgerId; }
    public String getTransactionUuid() { return transactionUuid; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public Long getMemberId() { return memberId; }
    public CurrencyType getCurrencyType() { return currencyType; }
    public TransactionType getTransactionType() { return transactionType; }
    public long getAmount() { return amount; }
    public long getBalanceBefore() { return balanceBefore; }
    public long getBalanceAfter() { return balanceAfter; }
    public String getReferenceType() { return referenceType; }
    public String getReferenceId() { return referenceId; }
    public Instant getCreatedAt() { return createdAt; }
}
