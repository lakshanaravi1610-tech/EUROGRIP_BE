package in.eurogrip.connect.controller;

import in.eurogrip.connect.service.ShopReferralService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class MechanicReferralController {

    private final ShopReferralService referralService;

    public MechanicReferralController(ShopReferralService referralService) {
        this.referralService = referralService;
    }

    @GetMapping("/mechanic/referrals")
    public String referrals(Model model) {
        var summary = referralService.summaryForCurrentMechanic();
        model.addAttribute("summary", summary);
        model.addAttribute("referralUrl", "/login?ref=" + summary.referralCode());
        return "mechanic/referrals";
    }
}
