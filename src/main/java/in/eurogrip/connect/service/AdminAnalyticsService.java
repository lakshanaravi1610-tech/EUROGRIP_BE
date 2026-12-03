package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.AdminAnalyticsReport;
import in.eurogrip.connect.dto.CampaignEffectiveness;
import in.eurogrip.connect.dto.SalesByRegion;
import in.eurogrip.connect.dto.TopTyreSales;
import in.eurogrip.connect.repository.AdminAnalyticsRepository;
import in.eurogrip.connect.repository.CampaignAnalyticsProjection;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AdminAnalyticsService {

    private static final int PERIOD_DAYS = 30;
    private static final int TOP_TYRE_LIMIT = 5;

    private final AdminAnalyticsRepository analytics;
    private final RlsContextService rlsContext;

    public AdminAnalyticsService(AdminAnalyticsRepository analytics, RlsContextService rlsContext) {
        this.analytics = analytics;
        this.rlsContext = rlsContext;
    }

    @Transactional(readOnly = true)
    public AdminAnalyticsReport reportForAdmin() {
        rlsContext.setCurrentUserContext("ADMIN");
        LocalDate periodStart = LocalDate.now().minusDays(PERIOD_DAYS - 1);
        CampaignAnalyticsProjection campaign = analytics.campaignEffectiveness();
        return new AdminAnalyticsReport(
                periodStart,
                analytics.countShops(),
                analytics.countActiveShops(periodStart, Instant.now().minusSeconds(PERIOD_DAYS * 24L * 60L * 60L)),
                analytics.countActivePremiumShops(),
                analytics.countRepeatOrderShops(),
                analytics.countVerifiedRecommendations(),
                analytics.sumTyreUnitsSince(periodStart),
                analytics.salesByRegionSince(periodStart).stream()
                        .map(row -> new SalesByRegion(
                                row.getRegion(),
                                valueOrZero(row.getTyreUnits()),
                                valueOrZero(row.getProfit())))
                        .toList(),
                analytics.topTyresSince(periodStart, TOP_TYRE_LIMIT).stream()
                        .map(row -> new TopTyreSales(row.getModel(), row.getTyreSize(), valueOrZero(row.getTyreUnits())))
                        .toList(),
                new CampaignEffectiveness(
                        valueOrZero(campaign.getEligibleShops()),
                        valueOrZero(campaign.getUnitsBeforeJoining()),
                        valueOrZero(campaign.getUnitsAfterJoining()),
                        valueOrZero(campaign.getProfitBeforeJoining()),
                        valueOrZero(campaign.getProfitAfterJoining())));
    }

    private static long valueOrZero(Long value) {
        return value == null ? 0 : value;
    }

    private static BigDecimal valueOrZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }
}
