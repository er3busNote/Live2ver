package com.live2ver.web.live.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "LIVE_CATEGORY")
public class LiveCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "CATEGORY_ID")
    private Long categoryId;

    @Column(name = "CATEGORY_CODE", nullable = false, unique = true, length = 50)
    private String categoryCode;

    @Column(name = "CATEGORY_NAME", nullable = false, length = 100)
    private String categoryName;

    @Column(name = "SORT_ORDER", nullable = false)
    private int sortOrder = 0;

    @Column(name = "ACTIVE", nullable = false)
    private boolean active = true;

    @Column(name = "CREATED_AT", nullable = false)
    private Instant createdAt;

    protected LiveCategory() {}

    public Long getCategoryId() { return categoryId; }
    public String getCategoryCode() { return categoryCode; }
    public String getCategoryName() { return categoryName; }
    public int getSortOrder() { return sortOrder; }
    public boolean isActive() { return active; }
}
