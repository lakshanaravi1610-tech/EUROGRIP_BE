package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.Reward;
import in.eurogrip.connect.entity.RewardCategory;
import java.util.UUID;

public record AdminRewardResponse(
        UUID id,
        String name,
        String description,
        RewardCategory category,
        long pointsCost,
        int stockQuantity,
        boolean active) {

    public static AdminRewardResponse from(Reward reward) {
        return new AdminRewardResponse(
                reward.getId(),
                reward.getName(),
                reward.getDescription(),
                reward.getCategory(),
                reward.getPointsCost(),
                reward.getStockQuantity(),
                reward.isActive());
    }
}
