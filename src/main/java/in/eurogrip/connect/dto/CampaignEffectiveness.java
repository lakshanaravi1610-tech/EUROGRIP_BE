package in.eurogrip.connect.dto;

import java.math.BigDecimal;

public record CampaignEffectiveness(
        long eligibleShops,
        long unitsBeforeJoining,
        long unitsAfterJoining,
        BigDecimal profitBeforeJoining,
        BigDecimal profitAfterJoining) {
}
