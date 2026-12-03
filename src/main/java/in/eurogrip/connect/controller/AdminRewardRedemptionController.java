package in.eurogrip.connect.controller;

import in.eurogrip.connect.service.RewardService;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AdminRewardRedemptionController {

    private final RewardService rewardService;

    public AdminRewardRedemptionController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/admin/reward-redemptions")
    public String redemptions(@PageableDefault(size = 20) Pageable pageable, Model model) {
        model.addAttribute("redemptions", rewardService.redemptionsForAdmin(pageable));
        return "admin/reward-redemptions";
    }

    @PostMapping("/admin/reward-redemptions/{id}/fulfill")
    public String fulfill(@PathVariable UUID id) {
        rewardService.fulfillForAdmin(id);
        return "redirect:/admin/reward-redemptions";
    }

    @PostMapping("/admin/reward-redemptions/{id}/cancel")
    public String cancel(@PathVariable UUID id) {
        rewardService.cancelForAdmin(id);
        return "redirect:/admin/reward-redemptions";
    }
}
