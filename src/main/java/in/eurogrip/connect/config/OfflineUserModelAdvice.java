package in.eurogrip.connect.config;

import in.eurogrip.connect.security.ShopPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class OfflineUserModelAdvice {

    @ModelAttribute
    public void addShopUserId(Model model) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof ShopPrincipal principal) {
            model.addAttribute("shopUserId", principal.userId().toString());
        }
    }
}
