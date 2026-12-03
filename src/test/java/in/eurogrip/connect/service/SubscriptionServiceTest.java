package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.entity.PremiumPlan;
import in.eurogrip.connect.entity.ShopSubscription;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.SubscriptionStatus;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.PremiumPlanRepository;
import in.eurogrip.connect.repository.ShopSubscriptionRepository;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SubscriptionServiceTest {

    @Mock
    private ShopSubscriptionRepository subscriptions;

    @Mock
    private PremiumPlanRepository plans;

    @Mock
    private ShopUserRepository users;

    @Mock
    private RlsContextService rlsContext;

    @InjectMocks
    private SubscriptionService service;

    @Test
    void onlyActiveMechanicSubscriptionsReceiveTheConfiguredDiscount() {
        UUID userId = UUID.randomUUID();
        ShopSubscription subscription = new ShopSubscription(
                new ShopUser("+919876543210", UserRole.MECHANIC));
        subscription.activate();
        PremiumPlan plan = org.mockito.Mockito.mock(PremiumPlan.class);
        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, "+919876543210", UserRole.MECHANIC));
        when(subscriptions.findByOwner_Id(userId)).thenReturn(Optional.of(subscription));
        when(plans.findById(PremiumPlan.PREMIUM_ID)).thenReturn(Optional.of(plan));
        when(plan.getDiscountPercent()).thenReturn(new BigDecimal("5.00"));

        assertEquals(new BigDecimal("5.00"), service.currentDiscountPercent());
    }

    @Test
    void pendingSubscriptionsDoNotReceiveDiscount() {
        UUID userId = UUID.randomUUID();
        ShopSubscription subscription = new ShopSubscription(
                new ShopUser("+919876543210", UserRole.MECHANIC));
        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, "+919876543210", UserRole.MECHANIC));
        when(subscriptions.findByOwner_Id(userId)).thenReturn(Optional.of(subscription));

        assertEquals(BigDecimal.ZERO, service.currentDiscountPercent());
        assertEquals(SubscriptionStatus.PENDING, subscription.getStatus());
        verify(plans, never()).findById(PremiumPlan.PREMIUM_ID);
    }
}
