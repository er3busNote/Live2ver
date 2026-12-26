package com.live2ver.web.gift.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "GIFT_ITEM")
public class GiftItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "GIFT_ID")
    private Long giftId;

    @Column(name = "GIFT_NAME", nullable = false, length = 100)
    private String giftName;

    @Column(name = "GIFT_PRICE", nullable = false)
    private long giftPrice;

    @Column(name = "ANIMATION_URL", length = 1000)
    private String animationUrl;

    @Column(name = "GIFT_STATUS", nullable = false, length = 20)
    private String giftStatus = "ACTIVE";

    @Column(name = "SORT_ORDER", nullable = false)
    private int sortOrder = 0;

    protected GiftItem() {}

    public Long getGiftId() { return giftId; }
    public String getGiftName() { return giftName; }
    public long getGiftPrice() { return giftPrice; }
    public String getAnimationUrl() { return animationUrl; }
    public String getGiftStatus() { return giftStatus; }
    public int getSortOrder() { return sortOrder; }
}
