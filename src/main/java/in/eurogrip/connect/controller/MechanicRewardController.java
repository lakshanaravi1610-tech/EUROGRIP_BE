package in.eurogrip.connect.controller;

import in.eurogrip.connect.service.RewardService;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MechanicRewardController {

    private final RewardService rewardService;

    public MechanicRewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/mechanic/rewards")
    public String rewards(@PageableDefault(size = 12) Pageable pageable, Model model) {
        model.addAttribute("rewards", rewardService.availableRewardsForCurrentUser(pageable));
        model.addAttribute("balance", rewardService.balanceForCurrentUser());
        model.addAttribute("redemptions", rewardService.redemptionsForCurrentUser(pageable));
        return "mechanic/rewards";
    }

    @PostMapping("/mechanic/rewards/{rewardId}/redeem")
    public String redeem(@PathVariable UUID rewardId, RedirectAttributes redirectAttributes) {
        try {
            rewardService.requestRedemption(rewardId);
            redirectAttributes.addFlashAttribute("redemptionSaved", true);
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode().value() != HttpStatus.CONFLICT.value()) {
                throw exception;
            }
            redirectAttributes.addFlashAttribute("redemptionError", true);
        }
        return "redirect:/mechanic/rewards";
    }
}
