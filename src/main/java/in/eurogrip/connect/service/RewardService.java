package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.RewardBalance;
import in.eurogrip.connect.dto.RewardForm;
import in.eurogrip.connect.dto.RewardRedemptionResponse;
import in.eurogrip.connect.dto.RewardResponse;
import in.eurogrip.connect.entity.Reward;
import in.eurogrip.connect.entity.RewardRedemption;
import in.eurogrip.connect.entity.RewardStatus;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.repository.RewardRedemptionRepository;
import in.eurogrip.connect.repository.RewardRepository;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.TyreSaleRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RewardService {

    private static final List<RewardStatus> COMMITTED_STATUSES =
            List.of(RewardStatus.PENDING, RewardStatus.FULFILLED);

    private final RewardRepository rewards;
    private final RewardRedemptionRepository redemptions;
    private final ShopUserRepository users;
    private final TyreSaleRepository sales;
    private final RlsContextService rlsContext;

    public RewardService(
            RewardRepository rewards,
            RewardRedemptionRepository redemptions,
            ShopUserRepository users,
            TyreSaleRepository sales,
            RlsContextService rlsContext) {
        this.rewards = rewards;
        this.redemptions = redemptions;
        this.users = users;
        this.sales = sales;
        this.rlsContext = rlsContext;
    }

    @Transactional(readOnly = true)
    public Page<RewardResponse> availableRewardsForCurrentUser(Pageable pageable) {
        rlsContext.setCurrentUserContext("MECHANIC");
        return rewards.findByActiveTrueAndStockQuantityGreaterThanOrderByNameAsc(0, boundedPage(pageable))
                .map(RewardResponse::from);
    }

    @Transactional(readOnly = true)
    public RewardBalance balanceForCurrentUser() {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        return balanceFor(principal.userId());
    }

    @Transactional(readOnly = true)
    public Page<RewardRedemptionResponse> redemptionsForCurrentUser(Pageable pageable) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        return redemptions.findByOwner_IdOrderByRequestedAtDesc(principal.userId(), boundedPage(pageable))
                .map(RewardRedemptionResponse::from);
    }

    @Transactional
    public RewardRedemptionResponse requestRedemption(UUID rewardId) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        ShopUser owner = users.findByIdForUpdate(principal.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shop account not found."));
        Reward reward = rewards.findByIdForUpdate(rewardId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reward not found."));
        if (!reward.isActive() || reward.getStockQuantity() < 1) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This reward is no longer available.");
        }

        RewardBalance balance = balanceFor(principal.userId());
        if (balance.availablePoints() < reward.getPointsCost()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "There are not enough available reward points.");
        }

        reward.reserveOne();
        return RewardRedemptionResponse.from(redemptions.save(new RewardRedemption(owner, reward)));
    }

    @Transactional(readOnly = true)
    public Page<Reward> rewardsForAdmin(Pageable pageable) {
        rlsContext.setCurrentUserContext("ADMIN");
        return rewards.findAll(boundedPage(pageable));
    }

    @Transactional(readOnly = true)
    public Reward rewardForAdmin(UUID id) {
        rlsContext.setCurrentUserContext("ADMIN");
        return rewards.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reward not found."));
    }

    @Transactional
    public Reward saveForAdmin(RewardForm form) {
        rlsContext.setCurrentUserContext("ADMIN");
        if (form == null
                || form.getName() == null
                || form.getName().isBlank()
                || form.getName().length() > 120
                || form.getDescription() == null
                || form.getDescription().isBlank()
                || form.getDescription().length() > 500
                || form.getCategory() == null
                || form.getPointsCost() < 1
                || form.getStockQuantity() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check the reward details and try again.");
        }
        Reward reward = form.getId() == null
                ? new Reward(
                        form.getName(),
                        form.getDescription(),
                        form.getCategory(),
                        form.getPointsCost(),
                        form.getStockQuantity(),
                        form.isActive())
                : rewards.findByIdForUpdate(form.getId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reward not found."));
        if (form.getId() != null) {
            reward.update(
                    form.getName(),
                    form.getDescription(),
                    form.getCategory(),
                    form.getPointsCost(),
                    form.getStockQuantity(),
                    form.isActive());
        }
        return rewards.save(reward);
    }

    @Transactional(readOnly = true)
    public Page<RewardRedemptionResponse> redemptionsForAdmin(Pageable pageable) {
        rlsContext.setCurrentUserContext("ADMIN");
        return redemptions.findAll(boundedPage(pageable)).map(RewardRedemptionResponse::from);
    }

    @Transactional
    public void fulfillForAdmin(UUID redemptionId) {
        rlsContext.setCurrentUserContext("ADMIN");
        RewardRedemption redemption = lockRedemptionAndOwner(redemptionId);
        try {
            redemption.fulfill();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    @Transactional
    public void cancelForAdmin(UUID redemptionId) {
        rlsContext.setCurrentUserContext("ADMIN");
        RewardRedemption redemption = lockRedemptionAndOwner(redemptionId);
        try {
            Reward reward = rewards.findByIdForUpdate(redemption.getReward().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reward not found."));
            redemption.cancel();
            reward.returnOne();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    private RewardRedemption lockRedemptionAndOwner(UUID redemptionId) {
        RewardRedemption initial = redemptions.findById(redemptionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reward request not found."));
        users.findByIdForUpdate(initial.getOwner().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shop account not found."));
        return redemptions.findByIdForUpdate(redemptionId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reward request not found."));
    }

    private RewardBalance balanceFor(UUID ownerId) {
        Long earnedTotal = sales.sumPointsByOwner(ownerId);
        Long committedTotal = redemptions.sumCommittedPointsByOwner(ownerId, COMMITTED_STATUSES);
        long earned = earnedTotal == null ? 0 : earnedTotal;
        long committed = committedTotal == null ? 0 : committedTotal;
        return new RewardBalance(earned, committed, earned >= committed ? earned - committed : 0);
    }

    private static Pageable boundedPage(Pageable pageable) {
        int page = Math.max(0, Math.min(pageable.getPageNumber(), 100000));
        int size = Math.max(1, Math.min(pageable.getPageSize(), 100));
        return PageRequest.of(page, size, pageable.getSort());
    }
}
