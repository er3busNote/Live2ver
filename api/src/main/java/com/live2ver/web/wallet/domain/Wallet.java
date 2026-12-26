package com.live2ver.web.wallet.domain;

import com.live2ver.web.wallet.enums.CurrencyType;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "WALLET")
public class Wallet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "WALLET_ID")
    private Long walletId;

    @Column(name = "MEMBER_ID", nullable = false)
    private Long memberId;

    @Enumerated(EnumType.STRING)
    @Column(name = "CURRENCY_TYPE", nullable = false, length = 20)
    private CurrencyType currencyType;

    @Column(name = "BALANCE", nullable = false)
    private long balance = 0L;

    @Column(name = "UPDATED_AT", nullable = false)
    private Instant updatedAt;

    protected Wallet() {}

    public Wallet(Long memberId, CurrencyType currencyType) {
        this.memberId = memberId;
        this.currencyType = currencyType;
        this.balance = 0L;
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() { this.updatedAt = Instant.now(); }

    public long credit(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be positive");
        this.balance += amount;
        this.updatedAt = Instant.now();
        return this.balance;
    }

    public long debit(long amount) {
        if (amount <= 0) throw new IllegalArgumentException("amount must be positive");
        if (this.balance < amount) throw new IllegalStateException("insufficient balance");
        this.balance -= amount;
        this.updatedAt = Instant.now();
        return this.balance;
    }

    public Long getWalletId() { return walletId; }
    public Long getMemberId() { return memberId; }
    public CurrencyType getCurrencyType() { return currencyType; }
    public long getBalance() { return balance; }
    public Instant getUpdatedAt() { return updatedAt; }
}
