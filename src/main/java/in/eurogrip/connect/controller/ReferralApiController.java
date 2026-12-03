package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.MechanicReferralSummary;
import in.eurogrip.connect.service.ShopReferralService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/referrals")
public class ReferralApiController {

    private final ShopReferralService referralService;

    public ReferralApiController(ShopReferralService referralService) {
        this.referralService = referralService;
    }

    @GetMapping("/me")
    public MechanicReferralSummary myReferrals() {
        return referralService.summaryForCurrentMechanic();
    }
}
