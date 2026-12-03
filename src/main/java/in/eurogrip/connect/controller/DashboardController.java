package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.SaleSummary;
import in.eurogrip.connect.service.AdminAnalyticsService;
import in.eurogrip.connect.service.TyreSaleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final TyreSaleService saleService;
    private final AdminAnalyticsService analyticsService;

    public DashboardController(TyreSaleService saleService, AdminAnalyticsService analyticsService) {
        this.saleService = saleService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("phoneNumber", authentication.getName());
        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .orElse("MECHANIC");
        model.addAttribute("role", role);
        model.addAttribute("summary", "MECHANIC".equals(role)
                ? saleService.summaryForCurrentUser()
                : SaleSummary.empty());
        if ("ADMIN".equals(role)) {
            model.addAttribute("analytics", analyticsService.reportForAdmin());
        }
        return "dashboard";
    }
}
