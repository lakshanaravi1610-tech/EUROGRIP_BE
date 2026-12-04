package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.AdminSubscriptionResponse;
import in.eurogrip.connect.dto.SubscriptionOverview;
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
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SubscriptionService {

    private static final BigDecimal MAX_DISCOUNT = new BigDecimal("50.00");

    private final ShopSubscriptionRepository subscriptions;
    private final PremiumPlanRepository plans;
    private final ShopUserRepository users;
    private final RlsContextService rlsContext;

    public SubscriptionService(
            ShopSubscriptionRepository subscriptions,
            PremiumPlanRepository plans,
            ShopUserRepository users,
            RlsContextService rlsContext) {
        this.subscriptions = subscriptions;
        this.plans = plans;
        this.users = users;
        this.rlsContext = rlsContext;
    }

    @Transactional(readOnly = true)
    public SubscriptionOverview overviewForCurrentMechanic() {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        SubscriptionStatus status = subscriptions.findByOwner_Id(principal.userId())
                .map(ShopSubscription::getStatus)
                .orElse(SubscriptionStatus.INACTIVE);
        return new SubscriptionOverview(status, premiumPlan().getDiscountPercent());
    }

    @Transactional(readOnly = true)
    public Page<AdminSubscriptionResponse> subscriptionResponsesForAdmin(Pageable pageable) {
        rlsContext.setCurrentUserContext("ADMIN");
        return subscriptions.findAll(pageable).map(AdminSubscriptionResponse::from);
    }

    @Transactional(readOnly = true)
    public BigDecimal currentDiscountPercent() {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        if (principal.role() != UserRole.MECHANIC) {
            return BigDecimal.ZERO;
        }
        return subscriptions.findByOwner_Id(principal.userId())
                .filter(subscription -> subscription.getStatus() == SubscriptionStatus.ACTIVE)
                .map(subscription -> premiumPlan().getDiscountPercent())
                .orElse(BigDecimal.ZERO);
    }

    @Transactional
    public void requestPremiumForCurrentMechanic() {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        ShopSubscription subscription = subscriptions.findByOwner_Id(principal.userId()).orElse(null);
        try {
            if (subscription == null) {
                subscription = new ShopSubscription(users.getReferenceById(principal.userId()));
            } else {
                subscription.requestPremium();
            }
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
        subscriptions.save(subscription);
    }

    @Transactional(readOnly = true)
    public PremiumPlan premiumPlanForAdmin() {
        rlsContext.setCurrentUserContext("ADMIN");
        return premiumPlan();
    }

    @Transactional
    public void updatePremiumDiscountForAdmin(BigDecimal discountPercent) {
        rlsContext.setCurrentUserContext("ADMIN");
        if (discountPercent == null || discountPercent.compareTo(BigDecimal.ZERO) < 0
                || discountPercent.compareTo(MAX_DISCOUNT) > 0
                || discountPercent.stripTrailingZeros().scale() > 2) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Premium discount must be between 0 and 50 percent.");
        }
        PremiumPlan plan = premiumPlan();
        plan.updateDiscountPercent(discountPercent);
        plans.save(plan);
    }

    @Transactional
    public void activateForAdmin(UUID ownerId) {
        rlsContext.setCurrentUserContext("ADMIN");
        ShopSubscription subscription = findForAdmin(ownerId);
        try {
            subscription.activate();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    @Transactional
    public void deactivateForAdmin(UUID ownerId) {
        rlsContext.setCurrentUserContext("ADMIN");
        ShopSubscription subscription = findForAdmin(ownerId);
        try {
            subscription.deactivate();
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
    }

    private ShopSubscription findForAdmin(UUID ownerId) {
        return subscriptions.findByOwner_Id(ownerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Subscription not found."));
    }

    private PremiumPlan premiumPlan() {
        return plans.findById(PremiumPlan.PREMIUM_ID)
                .orElseThrow(() -> new IllegalStateException("Premium plan configuration is missing."));
    }
}
