package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.RewardBalance;
import in.eurogrip.connect.dto.RewardRedemptionResponse;
import in.eurogrip.connect.dto.RewardResponse;
import in.eurogrip.connect.service.RewardService;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class RewardApiController {

    private final RewardService rewardService;

    public RewardApiController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/rewards")
    public Page<RewardResponse> rewards(@PageableDefault(size = 20) Pageable pageable) {
        return rewardService.availableRewardsForCurrentUser(pageable);
    }

    @GetMapping("/rewards/balance")
    public RewardBalance balance() {
        return rewardService.balanceForCurrentUser();
    }

    @GetMapping("/reward-redemptions")
    public Page<RewardRedemptionResponse> myRedemptions(@PageableDefault(size = 20) Pageable pageable) {
        return rewardService.redemptionsForCurrentUser(pageable);
    }

    @PostMapping("/rewards/{id}/redemptions")
    @ResponseStatus(HttpStatus.CREATED)
    public RewardRedemptionResponse redeem(@PathVariable UUID id) {
        return rewardService.requestRedemption(id);
    }
}
