package in.eurogrip.connect.entity;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import org.hibernate.annotations.BatchSize;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "tyre_orders")
public class TyreOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    @BatchSize(size = 20)
    private ShopUser owner;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TyreOrderStatus status = TyreOrderStatus.PENDING;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal total;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "offline_request_id", updatable = false)
    private UUID offlineRequestId;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    @BatchSize(size = 20)
    private List<TyreOrderItem> items = new ArrayList<>();

    protected TyreOrder() {
    }

    public TyreOrder(ShopUser owner, BigDecimal total) {
        this(owner, total, BigDecimal.ZERO, total);
    }

    public TyreOrder(ShopUser owner, BigDecimal subtotal, BigDecimal discountPercent, BigDecimal total) {
        this.owner = owner;
        this.subtotal = subtotal;
        this.discountPercent = discountPercent;
        this.total = total;
        this.status = TyreOrderStatus.PENDING;
    }

    @PrePersist
    void setCreatedAtIfMissing() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }

    public void addItem(TyreOrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void advanceTo(TyreOrderStatus nextStatus) {
        if (nextStatus == status) {
            return;
        }
        boolean validTransition = (status == TyreOrderStatus.PENDING && nextStatus == TyreOrderStatus.SHIPPED)
                || (status == TyreOrderStatus.SHIPPED && nextStatus == TyreOrderStatus.DELIVERED);
        if (!validTransition) {
            throw new IllegalStateException("Orders can only move from pending to shipped to delivered.");
        }
        status = nextStatus;
    }

    public UUID getId() {
        return id;
    }

    public ShopUser getOwner() {
        return owner;
    }

    public TyreOrderStatus getStatus() {
        return status;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public BigDecimal getDiscountAmount() {
        return subtotal.subtract(total);
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public UUID getOfflineRequestId() {
        return offlineRequestId;
    }

    public void setOfflineRequestId(UUID offlineRequestId) {
        this.offlineRequestId = offlineRequestId;
    }

    public List<TyreOrderItem> getItems() {
        return List.copyOf(items);
    }
}
