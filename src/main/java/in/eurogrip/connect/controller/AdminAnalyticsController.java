package in.eurogrip.connect.controller;

import in.eurogrip.connect.service.AdminAnalyticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;

    public AdminAnalyticsController(AdminAnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/admin/analytics")
    public String analytics(Model model) {
        model.addAttribute("report", analyticsService.reportForAdmin());
        return "admin/analytics";
    }
}
