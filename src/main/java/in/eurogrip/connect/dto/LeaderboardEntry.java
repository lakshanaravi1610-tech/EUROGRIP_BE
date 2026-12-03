package in.eurogrip.connect.dto;

import java.math.BigDecimal;

public record LeaderboardEntry(
        long rank,
        String shopName,
        String city,
        String state,
        long tyresSold,
        BigDecimal profit,
        long pointsEarned) {
}
