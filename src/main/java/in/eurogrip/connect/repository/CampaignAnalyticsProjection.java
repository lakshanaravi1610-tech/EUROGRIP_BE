package in.eurogrip.connect.repository;

import java.math.BigDecimal;

public interface CampaignAnalyticsProjection {
    Long getEligibleShops();
    Long getUnitsBeforeJoining();
    Long getUnitsAfterJoining();
    BigDecimal getProfitBeforeJoining();
    BigDecimal getProfitAfterJoining();
}
