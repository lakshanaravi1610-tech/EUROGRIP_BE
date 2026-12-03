package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.AdminAnalyticsReport;
import in.eurogrip.connect.service.AdminAnalyticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/analytics")
public class AdminAnalyticsApiController {

    private final AdminAnalyticsService analyticsService;

    public AdminAnalyticsApiController(AdminAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping
    public AdminAnalyticsReport report() {
        return analyticsService.reportForAdmin();
    }
}
