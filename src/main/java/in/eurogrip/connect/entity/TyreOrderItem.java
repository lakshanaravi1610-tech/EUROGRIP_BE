package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "tyre_order_items")
public class TyreOrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private TyreOrder order;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private TyreProduct product;

    @Column(name = "sku_snapshot", nullable = false, length = 40)
    private String sku;

    @Column(name = "model_snapshot", nullable = false, length = 120)
    private String model;

    @Column(name = "tyre_size_snapshot", nullable = false, length = 40)
    private String tyreSize;

    @Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false)
    private int quantity;

    protected TyreOrderItem() {
    }

    public TyreOrderItem(TyreProduct product, int quantity) {
        this(product, quantity, product.getPrice());
    }

    public TyreOrderItem(TyreProduct product, int quantity, BigDecimal unitPrice) {
        this.product = product;
        this.sku = product.getSku();
        this.model = product.getModel();
        this.tyreSize = product.getTyreSize();
        this.unitPrice = unitPrice;
        this.quantity = quantity;
    }

    void setOrder(TyreOrder order) {
        this.order = order;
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

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
