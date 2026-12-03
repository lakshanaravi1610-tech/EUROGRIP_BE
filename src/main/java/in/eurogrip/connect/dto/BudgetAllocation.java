package in.eurogrip.connect.dto;

import java.math.BigDecimal;

public record BudgetAllocation(String category, BigDecimal plannedAmount, BigDecimal actualSpend) {
}
