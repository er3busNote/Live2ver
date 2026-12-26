package com.live2ver.web.payment.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "PAYMENT_PRODUCT")
public class PaymentProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "PRODUCT_ID")
    private Long productId;

    @Column(name = "PRODUCT_CODE", nullable = false, unique = true, length = 50)
    private String productCode;

    @Column(name = "PRODUCT_NAME", nullable = false, length = 100)
    private String productName;

    @Column(name = "PRICE_AMOUNT", nullable = false)
    private long priceAmount;

    @Column(name = "CURRENCY_CODE", nullable = false, length = 10)
    private String currencyCode = "KRW";

    @Column(name = "COIN_AMOUNT", nullable = false)
    private long coinAmount;

    @Column(name = "BONUS_COIN_AMOUNT", nullable = false)
    private long bonusCoinAmount = 0L;

    @Column(name = "ACTIVE", nullable = false)
    private boolean active = true;

    @Column(name = "SORT_ORDER", nullable = false)
    private int sortOrder = 0;

    protected PaymentProduct() {}

    public long totalCoins() {
        return coinAmount + bonusCoinAmount;
    }

    public Long getProductId() { return productId; }
    public String getProductCode() { return productCode; }
    public String getProductName() { return productName; }
    public long getPriceAmount() { return priceAmount; }
    public String getCurrencyCode() { return currencyCode; }
    public long getCoinAmount() { return coinAmount; }
    public long getBonusCoinAmount() { return bonusCoinAmount; }
    public boolean isActive() { return active; }
    public int getSortOrder() { return sortOrder; }
}
