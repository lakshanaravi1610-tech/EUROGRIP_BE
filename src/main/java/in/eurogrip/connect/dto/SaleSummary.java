package in.eurogrip.connect.dto;

import java.math.BigDecimal;

public record SaleSummary(long salesEntries, long tyresSold, BigDecimal totalProfit, long pointsEarned) {
}
