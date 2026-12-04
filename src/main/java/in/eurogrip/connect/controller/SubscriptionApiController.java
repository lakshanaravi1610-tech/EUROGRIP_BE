package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.AdminSubscriptionResponse;
import in.eurogrip.connect.dto.PremiumPlanForm;
import in.eurogrip.connect.dto.SubscriptionOverview;
import in.eurogrip.connect.service.SubscriptionService;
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

@RestController
@RequestMapping("/api")
public class SubscriptionApiController {

    private final SubscriptionService subscriptionService;

    public SubscriptionApiController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/subscription")
    public SubscriptionOverview mine() {
        return subscriptionService.overviewForCurrentMechanic();
    }

    @PostMapping("/subscription/request")
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionOverview request() {
        subscriptionService.requestPremiumForCurrentMechanic();
        return subscriptionService.overviewForCurrentMechanic();
    }

    @GetMapping("/admin/subscriptions")
    public Page<AdminSubscriptionResponse> all(
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return subscriptionService.subscriptionResponsesForAdmin(pageable);
    }

    @GetMapping("/admin/subscriptions/plan")
    public PremiumPlanForm plan() {
        return PremiumPlanForm.from(subscriptionService.premiumPlanForAdmin());
    }

    @PutMapping("/admin/subscriptions/plan")
    public PremiumPlanForm updatePlan(@Valid @RequestBody PremiumPlanForm form) {
        subscriptionService.updatePremiumDiscountForAdmin(form.getDiscountPercent());
        return plan();
    }

    @PostMapping("/admin/subscriptions/{ownerId}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activate(@PathVariable UUID ownerId) {
        subscriptionService.activateForAdmin(ownerId);
    }

    @PostMapping("/admin/subscriptions/{ownerId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID ownerId) {
        subscriptionService.deactivateForAdmin(ownerId);
    }
}
