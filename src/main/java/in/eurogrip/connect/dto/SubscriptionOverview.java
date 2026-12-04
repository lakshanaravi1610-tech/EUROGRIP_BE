package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.SubscriptionStatus;
import java.math.BigDecimal;

/** A mechanic's subscription status and the discount the Premium plan offers. */
public record SubscriptionOverview(SubscriptionStatus status, BigDecimal discountPercent) {
}
