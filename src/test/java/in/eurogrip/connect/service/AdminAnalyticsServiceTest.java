package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.AdminAnalyticsReport;
import in.eurogrip.connect.repository.AdminAnalyticsRepository;
import in.eurogrip.connect.repository.CampaignAnalyticsProjection;
import in.eurogrip.connect.repository.RegionAnalyticsProjection;
import in.eurogrip.connect.repository.TopTyreAnalyticsProjection;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminAnalyticsServiceTest {

    @Mock
    private AdminAnalyticsRepository analytics;

    @Mock
    private RlsContextService rlsContext;

    @InjectMocks
    private AdminAnalyticsService service;

    @Test
    void mapsAdminActivitySalesAndCampaignAggregates() {
        RegionAnalyticsProjection region = mock(RegionAnalyticsProjection.class);
        when(region.getRegion()).thenReturn("Tamil Nadu");
        when(region.getTyreUnits()).thenReturn(27L);
        when(region.getProfit()).thenReturn(new BigDecimal("1800.00"));
        TopTyreAnalyticsProjection tyre = mock(TopTyreAnalyticsProjection.class);
        when(tyre.getModel()).thenReturn("Rib");
        when(tyre.getTyreSize()).thenReturn("90/90-12");
        when(tyre.getTyreUnits()).thenReturn(27L);
        CampaignAnalyticsProjection campaign = mock(CampaignAnalyticsProjection.class);
        when(campaign.getEligibleShops()).thenReturn(8L);
        when(campaign.getUnitsBeforeJoining()).thenReturn(40L);
        when(campaign.getUnitsAfterJoining()).thenReturn(55L);
        when(campaign.getProfitBeforeJoining()).thenReturn(new BigDecimal("1200.00"));
        when(campaign.getProfitAfterJoining()).thenReturn(new BigDecimal("1650.00"));
        when(analytics.campaignEffectiveness()).thenReturn(campaign);
        when(analytics.countShops()).thenReturn(20L);
        when(analytics.countActiveShops(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.any()))
                .thenReturn(12L);
        when(analytics.countActivePremiumShops()).thenReturn(5L);
        when(analytics.countRepeatOrderShops()).thenReturn(7L);
        when(analytics.countVerifiedRecommendations()).thenReturn(3L);
        when(analytics.sumTyreUnitsSince(org.mockito.ArgumentMatchers.any())).thenReturn(90L);
        when(analytics.salesByRegionSince(org.mockito.ArgumentMatchers.any())).thenReturn(List.of(region));
        when(analytics.topTyresSince(org.mockito.ArgumentMatchers.any(), org.mockito.ArgumentMatchers.eq(5)))
                .thenReturn(List.of(tyre));

        AdminAnalyticsReport report = service.reportForAdmin();

        assertEquals(20, report.totalShops());
        assertEquals(12, report.activeShops());
        assertEquals(5, report.activePremiumShops());
        assertEquals(7, report.repeatOrderShops());
        assertEquals(3, report.verifiedRecommendations());
        assertEquals(90, report.tyreUnitsLast30Days());
        assertEquals("Tamil Nadu", report.salesByRegion().get(0).region());
        assertEquals(27, report.topTyres().get(0).tyreUnits());
        assertEquals(55, report.campaignEffectiveness().unitsAfterJoining());
        verify(rlsContext).setCurrentUserContext("ADMIN");
    }
}
