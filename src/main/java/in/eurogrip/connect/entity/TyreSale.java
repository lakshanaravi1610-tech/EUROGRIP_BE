package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "tyre_sales")
public class TyreSale {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_user_id", nullable = false)
    private ShopUser owner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private TyreProduct product;

    @Column(name = "sku_snapshot", nullable = false, length = 40)
    private String sku;

    @Column(name = "model_snapshot", nullable = false, length = 120)
    private String model;

    @Column(name = "tyre_size_snapshot", nullable = false, length = 40)
    private String tyreSize;

    @Column(nullable = false)
    private int quantity;

    @Column(name = "unit_cost", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "selling_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal profit;

    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded;

    @Column(name = "sold_at", nullable = false)
    private LocalDate soldAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "offline_request_id", updatable = false)
    private UUID offlineRequestId;

    @Column(name = "customer_name", length = 80)
    private String customerName;

    @Column(name = "customer_phone", length = 20)
    private String customerPhone;

    @Column(name = "vehicle_number", length = 12)
    private String vehicleNumber;

    protected TyreSale() {
    }

    public TyreSale(
            ShopUser owner, TyreProduct product, int quantity, BigDecimal sellingPrice,
            LocalDate soldAt, int pointsAwarded) {
        this.owner = owner;
        this.product = product;
        this.sku = product.getSku();
        this.model = product.getModel();
        this.tyreSize = product.getTyreSize();
        this.quantity = quantity;
        this.unitCost = product.getPrice();
        this.sellingPrice = sellingPrice;
        this.profit = sellingPrice.subtract(unitCost).multiply(BigDecimal.valueOf(quantity));
        this.pointsAwarded = pointsAwarded;
        this.soldAt = soldAt;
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

    public TyreProduct getProduct() {
        return product;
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

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public BigDecimal getProfit() {
        return profit;
    }

    public int getPointsAwarded() {
        return pointsAwarded;
    }

    public LocalDate getSoldAt() {
        return soldAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCustomer(String name, String phone, String vehicle) {
        this.customerName = name;
        this.customerPhone = phone;
        this.vehicleNumber = vehicle;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public UUID getOfflineRequestId() {
        return offlineRequestId;
    }

    public void setOfflineRequestId(UUID offlineRequestId) {
        this.offlineRequestId = offlineRequestId;
    }
}
