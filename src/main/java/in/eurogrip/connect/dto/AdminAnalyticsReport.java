package in.eurogrip.connect.dto;

import java.time.LocalDate;
import java.util.List;

public record AdminAnalyticsReport(
        LocalDate periodStart,
        long totalShops,
        long activeShops,
        long activePremiumShops,
        long repeatOrderShops,
        long verifiedRecommendations,
        long tyreUnitsLast30Days,
        List<SalesByRegion> salesByRegion,
        List<TopTyreSales> topTyres,
        CampaignEffectiveness campaignEffectiveness) {

    public AdminAnalyticsReport {
        salesByRegion = List.copyOf(salesByRegion);
        topTyres = List.copyOf(topTyres);
    }
}
