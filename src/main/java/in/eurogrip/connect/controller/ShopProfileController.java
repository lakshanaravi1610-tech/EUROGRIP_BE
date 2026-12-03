package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.ShopProfileForm;
import in.eurogrip.connect.service.ShopProfileService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ShopProfileController {

    private final ShopProfileService shopProfileService;

    public ShopProfileController(ShopProfileService shopProfileService) {
        this.shopProfileService = shopProfileService;
    }

    @GetMapping("/mechanic/shop")
    public String profile(Model model) {
        model.addAttribute("form", shopProfileService.profileForCurrentMechanic());
        return "mechanic/shop-profile";
    }

    @PostMapping("/mechanic/shop")
    public String updateProfile(
            @Valid @ModelAttribute("form") ShopProfileForm form,
            BindingResult bindingResult,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "mechanic/shop-profile";
        }
        shopProfileService.updateProfileForCurrentMechanic(form);
        redirectAttributes.addFlashAttribute("profileSaved", true);
        return "redirect:/mechanic/shop";
    }
}
