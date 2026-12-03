package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.ProgramEconomics;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

public record ProgramEconomicsReport(
        BigDecimal businessUnitRevenue,
        BigDecimal budgetPercent,
        BigDecimal totalBudget,
        BigDecimal totalSpent,
        BigDecimal remainingBudget,
        BigDecimal utilizationPercent,
        List<BudgetAllocation> allocations) {

    public ProgramEconomicsReport {
        allocations = List.copyOf(allocations);
    }

    public static ProgramEconomicsReport from(ProgramEconomics settings) {
        BigDecimal budget = settings.getBusinessUnitRevenue()
                .multiply(settings.getBudgetPercent())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        BigDecimal equalShare = budget.divide(BigDecimal.valueOf(4), 2, RoundingMode.DOWN);
        BigDecimal remainder = budget.subtract(equalShare.multiply(BigDecimal.valueOf(3)));
        List<BudgetAllocation> allocations = List.of(
                new BudgetAllocation("discounts", equalShare, settings.getSubscriptionDiscountSpend()),
                new BudgetAllocation("rewards", equalShare, settings.getRewardsSpend()),
                new BudgetAllocation("hosting", equalShare, settings.getHostingSpend()),
                new BudgetAllocation("activation", remainder, settings.getFieldActivationSpend()));
        BigDecimal spent = allocations.stream()
                .map(BudgetAllocation::actualSpend)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal utilization = budget.signum() == 0
                ? null
                : spent.multiply(new BigDecimal("100")).divide(budget, 2, RoundingMode.HALF_UP);
        return new ProgramEconomicsReport(
                settings.getBusinessUnitRevenue(),
                settings.getBudgetPercent(),
                budget,
                spent,
                budget.subtract(spent),
                utilization,
                allocations);
    }

    public String plannedSeries() {
        return allocations.stream()
                .map(allocation -> allocation.plannedAmount().toPlainString())
                .collect(Collectors.joining(","));
    }

    public String actualSeries() {
        return allocations.stream()
                .map(allocation -> allocation.actualSpend().toPlainString())
                .collect(Collectors.joining(","));
    }
}
