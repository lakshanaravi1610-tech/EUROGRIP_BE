package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.ShopSubscription;
import in.eurogrip.connect.entity.SubscriptionStatus;
import java.time.Instant;
import java.util.UUID;

public record AdminSubscriptionResponse(
        UUID ownerId,
        String phoneNumber,
        SubscriptionStatus status,
        Instant requestedAt,
        Instant activatedAt) {

    public static AdminSubscriptionResponse from(ShopSubscription subscription) {
        return new AdminSubscriptionResponse(
                subscription.getOwner().getId(),
                subscription.getOwner().getPhoneNumber(),
                subscription.getStatus(),
                subscription.getRequestedAt(),
                subscription.getActivatedAt());
    }
}
