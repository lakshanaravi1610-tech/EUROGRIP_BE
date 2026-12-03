package in.eurogrip.connect.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "program_economics")
public class ProgramEconomics {

    @Id
    private Integer id = 1;

    @Column(name = "business_unit_revenue", nullable = false, precision = 14, scale = 2)
    private BigDecimal businessUnitRevenue = BigDecimal.ZERO;

    @Column(name = "budget_percent", nullable = false, precision = 4, scale = 2)
    private BigDecimal budgetPercent = new BigDecimal("1.50");

    @Column(name = "subscription_discount_spend", nullable = false, precision = 14, scale = 2)
    private BigDecimal subscriptionDiscountSpend = BigDecimal.ZERO;

    @Column(name = "rewards_spend", nullable = false, precision = 14, scale = 2)
    private BigDecimal rewardsSpend = BigDecimal.ZERO;

    @Column(name = "hosting_spend", nullable = false, precision = 14, scale = 2)
    private BigDecimal hostingSpend = BigDecimal.ZERO;

    @Column(name = "field_activation_spend", nullable = false, precision = 14, scale = 2)
    private BigDecimal fieldActivationSpend = BigDecimal.ZERO;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected ProgramEconomics() {
    }

    public ProgramEconomics(
            BigDecimal businessUnitRevenue,
            BigDecimal budgetPercent,
            BigDecimal subscriptionDiscountSpend,
            BigDecimal rewardsSpend,
            BigDecimal hostingSpend,
            BigDecimal fieldActivationSpend) {
        update(
                businessUnitRevenue,
                budgetPercent,
                subscriptionDiscountSpend,
                rewardsSpend,
                hostingSpend,
                fieldActivationSpend);
    }

    public void update(
            BigDecimal businessUnitRevenue,
            BigDecimal budgetPercent,
            BigDecimal subscriptionDiscountSpend,
            BigDecimal rewardsSpend,
            BigDecimal hostingSpend,
            BigDecimal fieldActivationSpend) {
        this.businessUnitRevenue = businessUnitRevenue;
        this.budgetPercent = budgetPercent;
        this.subscriptionDiscountSpend = subscriptionDiscountSpend;
        this.rewardsSpend = rewardsSpend;
        this.hostingSpend = hostingSpend;
        this.fieldActivationSpend = fieldActivationSpend;
    }

    @PrePersist
    @PreUpdate
    void updateTimestamp() {
        updatedAt = Instant.now();
    }

    public Integer getId() { return id; }
    public BigDecimal getBusinessUnitRevenue() { return businessUnitRevenue; }
    public BigDecimal getBudgetPercent() { return budgetPercent; }
    public BigDecimal getSubscriptionDiscountSpend() { return subscriptionDiscountSpend; }
    public BigDecimal getRewardsSpend() { return rewardsSpend; }
    public BigDecimal getHostingSpend() { return hostingSpend; }
    public BigDecimal getFieldActivationSpend() { return fieldActivationSpend; }
    public Instant getUpdatedAt() { return updatedAt; }
}
