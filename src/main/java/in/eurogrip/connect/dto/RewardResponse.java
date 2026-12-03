package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.Reward;
import in.eurogrip.connect.entity.RewardCategory;
import java.time.Instant;
import java.util.UUID;

public record RewardResponse(
        UUID id,
        String name,
        String description,
        RewardCategory category,
        long pointsCost,
        int stockQuantity,
        Instant createdAt) {

    public static RewardResponse from(Reward reward) {
        return new RewardResponse(
                reward.getId(),
                reward.getName(),
                reward.getDescription(),
                reward.getCategory(),
                reward.getPointsCost(),
                reward.getStockQuantity(),
                reward.getCreatedAt());
    }
}
