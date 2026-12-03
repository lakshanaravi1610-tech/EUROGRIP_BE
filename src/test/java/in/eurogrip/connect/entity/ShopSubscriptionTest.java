package in.eurogrip.connect.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ShopSubscriptionTest {

    @Test
    void onlyPendingRequestsCanActivateAndInactiveMembershipCanBeRequestedAgain() {
        ShopSubscription subscription = new ShopSubscription(new ShopUser("+919876543210", UserRole.MECHANIC));

        subscription.activate();

        assertEquals(SubscriptionStatus.ACTIVE, subscription.getStatus());
        subscription.deactivate();
        assertEquals(SubscriptionStatus.INACTIVE, subscription.getStatus());
        subscription.requestPremium();
        assertEquals(SubscriptionStatus.PENDING, subscription.getStatus());
    }

    @Test
    void cannotRequestPremiumWhileActiveOrAlreadyPending() {
        ShopSubscription subscription = new ShopSubscription(new ShopUser("+919876543210", UserRole.MECHANIC));
        assertThrows(IllegalStateException.class, subscription::requestPremium);
        subscription.activate();
        assertThrows(IllegalStateException.class, subscription::requestPremium);
    }
}
