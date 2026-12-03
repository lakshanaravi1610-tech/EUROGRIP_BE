package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.ProgramEconomics;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class ProgramEconomicsForm {

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal businessUnitRevenue;

    @NotNull
    @DecimalMin("1.50")
    @DecimalMax("2.00")
    @Digits(integer = 1, fraction = 2)
    private BigDecimal budgetPercent = new BigDecimal("1.50");

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal subscriptionDiscountSpend = BigDecimal.ZERO;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal rewardsSpend = BigDecimal.ZERO;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal hostingSpend = BigDecimal.ZERO;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 12, fraction = 2)
    private BigDecimal fieldActivationSpend = BigDecimal.ZERO;

    public static ProgramEconomicsForm from(ProgramEconomics settings) {
        ProgramEconomicsForm form = new ProgramEconomicsForm();
        form.setBusinessUnitRevenue(settings.getBusinessUnitRevenue());
        form.setBudgetPercent(settings.getBudgetPercent());
        form.setSubscriptionDiscountSpend(settings.getSubscriptionDiscountSpend());
        form.setRewardsSpend(settings.getRewardsSpend());
        form.setHostingSpend(settings.getHostingSpend());
        form.setFieldActivationSpend(settings.getFieldActivationSpend());
        return form;
    }

    public BigDecimal getBusinessUnitRevenue() { return businessUnitRevenue; }
    public void setBusinessUnitRevenue(BigDecimal businessUnitRevenue) { this.businessUnitRevenue = businessUnitRevenue; }
    public BigDecimal getBudgetPercent() { return budgetPercent; }
    public void setBudgetPercent(BigDecimal budgetPercent) { this.budgetPercent = budgetPercent; }
    public BigDecimal getSubscriptionDiscountSpend() { return subscriptionDiscountSpend; }
    public void setSubscriptionDiscountSpend(BigDecimal subscriptionDiscountSpend) { this.subscriptionDiscountSpend = subscriptionDiscountSpend; }
    public BigDecimal getRewardsSpend() { return rewardsSpend; }
    public void setRewardsSpend(BigDecimal rewardsSpend) { this.rewardsSpend = rewardsSpend; }
    public BigDecimal getHostingSpend() { return hostingSpend; }
    public void setHostingSpend(BigDecimal hostingSpend) { this.hostingSpend = hostingSpend; }
    public BigDecimal getFieldActivationSpend() { return fieldActivationSpend; }
    public void setFieldActivationSpend(BigDecimal fieldActivationSpend) { this.fieldActivationSpend = fieldActivationSpend; }
}
