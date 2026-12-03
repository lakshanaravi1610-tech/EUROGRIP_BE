package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.RewardCategory;
import in.eurogrip.connect.entity.RewardRedemption;
import in.eurogrip.connect.entity.RewardStatus;
import java.time.Instant;
import java.util.UUID;

public record RewardRedemptionResponse(
        UUID id,
        String phoneNumber,
        String rewardName,
        RewardCategory category,
        long pointsSpent,
        RewardStatus status,
        Instant requestedAt) {

    public static RewardRedemptionResponse from(RewardRedemption redemption) {
        return new RewardRedemptionResponse(
                redemption.getId(),
                redemption.getOwner().getPhoneNumber(),
                redemption.getRewardName(),
                redemption.getRewardCategory(),
                redemption.getPointsSpent(),
                redemption.getStatus(),
                redemption.getRequestedAt());
    }
}
