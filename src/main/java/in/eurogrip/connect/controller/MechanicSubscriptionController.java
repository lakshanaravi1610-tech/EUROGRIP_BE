package in.eurogrip.connect.controller;

import in.eurogrip.connect.entity.PremiumPlan;
import in.eurogrip.connect.entity.SubscriptionStatus;
import in.eurogrip.connect.service.SubscriptionService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class MechanicSubscriptionController {

    private final SubscriptionService subscriptionService;

    public MechanicSubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/mechanic/subscription")
    public String subscription(Model model) {
        SubscriptionStatus status = subscriptionService.statusForCurrentMechanic();
        PremiumPlan plan = subscriptionService.premiumPlanForCurrentMechanic();
        model.addAttribute("subscriptionStatus", status);
        model.addAttribute("discountPercent", plan.getDiscountPercent());
        return "mechanic/subscription";
    }

    @PostMapping("/mechanic/subscription/request")
    public String requestPremium(RedirectAttributes redirectAttributes) {
        subscriptionService.requestPremiumForCurrentMechanic();
        redirectAttributes.addFlashAttribute("requested", true);
        return "redirect:/mechanic/subscription";
    }
}
