package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "subscription_plans")
public class PremiumPlan {

    public static final String PREMIUM_ID = "PREMIUM";

    @Id
    @Column(length = 20)
    private String id;

    @Column(name = "discount_percent", nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercent;

    protected PremiumPlan() {
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void updateDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }
}
