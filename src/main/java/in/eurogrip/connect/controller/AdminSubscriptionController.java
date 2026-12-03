package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.PremiumPlanForm;
import in.eurogrip.connect.service.SubscriptionService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminSubscriptionController {

    private final SubscriptionService subscriptionService;

    public AdminSubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/admin/subscriptions")
    public String subscriptions(
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        model.addAttribute("subscriptions", subscriptionService.subscriptionsForAdmin(pageable));
        model.addAttribute("planForm", PremiumPlanForm.from(subscriptionService.premiumPlanForAdmin()));
        return "admin/subscriptions";
    }

    @PostMapping("/admin/subscriptions/plan")
    public String updatePlan(
            @Valid @ModelAttribute("planForm") PremiumPlanForm form,
            BindingResult bindingResult,
            @PageableDefault(size = 20, sort = "requestedAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("subscriptions", subscriptionService.subscriptionsForAdmin(pageable));
            return "admin/subscriptions";
        }
        subscriptionService.updatePremiumDiscountForAdmin(form.getDiscountPercent());
        redirectAttributes.addFlashAttribute("planSaved", true);
        return "redirect:/admin/subscriptions";
    }

    @PostMapping("/admin/subscriptions/{ownerId}/activate")
    public String activate(@PathVariable UUID ownerId) {
        subscriptionService.activateForAdmin(ownerId);
        return "redirect:/admin/subscriptions";
    }

    @PostMapping("/admin/subscriptions/{ownerId}/deactivate")
    public String deactivate(@PathVariable UUID ownerId) {
        subscriptionService.deactivateForAdmin(ownerId);
        return "redirect:/admin/subscriptions";
    }
}
