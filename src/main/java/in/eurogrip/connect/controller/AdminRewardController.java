package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.RewardForm;
import in.eurogrip.connect.entity.RewardCategory;
import in.eurogrip.connect.service.RewardService;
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

@Controller
public class AdminRewardController {

    private final RewardService rewardService;

    public AdminRewardController(RewardService rewardService) {
        this.rewardService = rewardService;
    }

    @GetMapping("/admin/rewards")
    public String rewards(
            @PageableDefault(size = 30, sort = "name") Pageable pageable,
            Model model) {
        model.addAttribute("rewards", rewardService.rewardsForAdmin(pageable));
        return "admin/rewards";
    }

    @GetMapping("/admin/rewards/new")
    public String newReward(Model model) {
        addFormOptions(model);
        model.addAttribute("form", new RewardForm());
        model.addAttribute("editing", false);
        return "admin/reward-form";
    }

    @GetMapping("/admin/rewards/{id}/edit")
    public String editReward(@PathVariable UUID id, Model model) {
        addFormOptions(model);
        model.addAttribute("form", RewardForm.from(rewardService.rewardForAdmin(id)));
        model.addAttribute("editing", true);
        return "admin/reward-form";
    }

    @PostMapping("/admin/rewards")
    public String saveReward(
            @Valid @ModelAttribute("form") RewardForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            addFormOptions(model);
            model.addAttribute("editing", form.getId() != null);
            return "admin/reward-form";
        }
        rewardService.saveForAdmin(form);
        return "redirect:/admin/rewards";
    }

    private static void addFormOptions(Model model) {
        model.addAttribute("categories", RewardCategory.values());
    }
}
