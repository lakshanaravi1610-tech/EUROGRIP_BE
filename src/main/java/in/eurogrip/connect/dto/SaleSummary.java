package in.eurogrip.connect.dto;

import java.math.BigDecimal;

public record SaleSummary(long salesEntries, long tyresSold, BigDecimal totalProfit, long pointsEarned) {

    public static SaleSummary empty() {
        return new SaleSummary(0, 0, BigDecimal.ZERO, 0);
    }
}
