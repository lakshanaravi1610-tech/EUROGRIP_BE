package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.PremiumPlan;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class PremiumPlanForm {

    @NotNull
    @DecimalMin("0.00")
    @DecimalMax("50.00")
    @Digits(integer = 2, fraction = 2)
    private BigDecimal discountPercent;

    public static PremiumPlanForm from(PremiumPlan plan) {
        PremiumPlanForm form = new PremiumPlanForm();
        form.setDiscountPercent(plan.getDiscountPercent());
        return form;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }
}
