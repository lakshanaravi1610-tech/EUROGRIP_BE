package in.eurogrip.connect.repository;

import java.math.BigDecimal;

public interface RegionAnalyticsProjection {
    String getRegion();
    Long getTyreUnits();
    BigDecimal getProfit();
}
