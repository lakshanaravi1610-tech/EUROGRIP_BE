package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "tyre_products")
public class TyreProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, length = 40)
    private String sku;

    @Column(nullable = false, length = 120)
    private String model;

    @Column(name = "tyre_size", nullable = false, length = 40)
    private String tyreSize;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @Column(name = "stock_quantity", nullable = false)
    private int stockQuantity;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TyreProduct() {
    }

    public TyreProduct(String sku, String model, String tyreSize, BigDecimal price, int stockQuantity) {
        this.sku = sku;
        this.model = model;
        this.tyreSize = tyreSize;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.active = true;
    }

    @PrePersist
    void setCreationTimes() {
        Instant now = Instant.now();
        if (createdAt == null) {
            createdAt = now;
        }
        updatedAt = now;
    }

    @PreUpdate
    void setUpdatedAt() {
        updatedAt = Instant.now();
    }

    public void update(String sku, String model, String tyreSize, BigDecimal price, int stockQuantity, boolean active) {
        this.sku = sku;
        this.model = model;
        this.tyreSize = tyreSize;
        this.price = price;
        this.stockQuantity = stockQuantity;
        this.active = active;
    }

    public void reserveStock(int quantity) {
        if (!active || quantity < 1 || stockQuantity < quantity) {
            throw new IllegalStateException("Requested tyre quantity is not available.");
        }
        stockQuantity -= quantity;
    }

    public UUID getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getModel() {
        return model;
    }

    public String getTyreSize() {
        return tyreSize;
    }

    public BigDecimal getPrice() {
        return price;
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

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
