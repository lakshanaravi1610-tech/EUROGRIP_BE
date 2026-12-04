package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.AdminRewardResponse;
import in.eurogrip.connect.dto.RewardBalance;
import in.eurogrip.connect.dto.RewardForm;
import in.eurogrip.connect.dto.RewardRedemptionResponse;
import in.eurogrip.connect.dto.RewardResponse;
import in.eurogrip.connect.service.RewardService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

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

    @GetMapping("/admin/rewards")
    public Page<AdminRewardResponse> allRewards(@PageableDefault(size = 30, sort = "name") Pageable pageable) {
        return rewardService.rewardsForAdmin(pageable).map(AdminRewardResponse::from);
    }

    @GetMapping("/admin/rewards/{id}")
    public AdminRewardResponse reward(@PathVariable UUID id) {
        return AdminRewardResponse.from(rewardService.rewardForAdmin(id));
    }

    @PostMapping("/admin/rewards")
    @ResponseStatus(HttpStatus.CREATED)
    public AdminRewardResponse create(@Valid @RequestBody RewardForm form) {
        if (form.getId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Do not include an ID when creating a reward.");
        }
        return AdminRewardResponse.from(rewardService.saveForAdmin(form));
    }

    @PutMapping("/admin/rewards/{id}")
    public AdminRewardResponse update(@PathVariable UUID id, @Valid @RequestBody RewardForm form) {
        if (form.getId() != null && !id.equals(form.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reward ID does not match the URL.");
        }
        form.setId(id);
        return AdminRewardResponse.from(rewardService.saveForAdmin(form));
    }

    @GetMapping("/admin/reward-redemptions")
    public Page<RewardRedemptionResponse> allRedemptions(
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return rewardService.redemptionsForAdmin(pageable);
    }

    @PostMapping("/admin/reward-redemptions/{id}/fulfill")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void fulfill(@PathVariable UUID id) {
        rewardService.fulfillForAdmin(id);
    }

    @PostMapping("/admin/reward-redemptions/{id}/cancel")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable UUID id) {
        rewardService.cancelForAdmin(id);
    }
}
