package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rewards")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(nullable = false, length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RewardCategory category;

    @Column(name = "points_cost", nullable = false)
    private long pointsCost;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Reward() {
    }

    public Reward(
            String name,
            String description,
            RewardCategory category,
            long pointsCost,
            int stockQuantity,
            boolean active) {
        update(name, description, category, pointsCost, stockQuantity, active);
    }

    public void update(
            String name,
            String description,
            RewardCategory category,
            long pointsCost,
            int stockQuantity,
            boolean active) {
        this.name = name.trim();
        this.description = description.trim();
        this.category = category;
        this.pointsCost = pointsCost;
        this.stockQuantity = stockQuantity;
        this.active = active;
    }

    public void reserveOne() {
        if (!active || stockQuantity < 1) {
            throw new IllegalStateException("This reward is no longer available.");
        }
        stockQuantity--;
    }

    public void returnOne() {
        stockQuantity = Math.addExact(stockQuantity, 1);
    }

    @PrePersist
    void setCreatedAtIfMissing() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public RewardCategory getCategory() {
        return category;
    }

    public long getPointsCost() {
        return pointsCost;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
