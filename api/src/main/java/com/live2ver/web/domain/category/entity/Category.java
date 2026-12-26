package com.live2ver.web.domain.category.entity;

import com.live2ver.web.domain.video.entity.Video;
import com.live2ver.web.global.common.uuid.UuidManager;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "CATEGORY", uniqueConstraints = @UniqueConstraint(name = "UK_NM", columnNames = "NM"))
public class Category {
    @Id @Column(name = "CAT_ID", length = 32) private String id;
    @Column(name = "NM", nullable = false, unique = true) private String name;
    @Column(name = "DSC", nullable = false) private String description;
    @Column(name = "CRT_AT", nullable = false) private Instant createdAt = Instant.now();
    @Column(name = "UPD_AT", nullable = false) private Instant updatedAt = Instant.now();
    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, orphanRemoval = true) private List<Video> videos = new ArrayList<>();
    protected Category() {}
    public Category(String name, String description) { this.name = name; this.description = description; }
    @PrePersist void generateCategoryId() { if (id == null) id = UuidManager.generateId(); createdAt = Instant.now(); updatedAt = Instant.now(); }
    @PreUpdate void updateCategory() { updatedAt = Instant.now(); }
    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
}
