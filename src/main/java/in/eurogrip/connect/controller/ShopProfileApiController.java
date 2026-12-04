package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.ShopProfileForm;
import in.eurogrip.connect.service.ShopProfileService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/shop-profile")
public class ShopProfileApiController {

    private final ShopProfileService shopProfileService;

    public ShopProfileApiController(ShopProfileService shopProfileService) {
        this.shopProfileService = shopProfileService;
    }

    @GetMapping
    public ShopProfileForm profile() {
        return shopProfileService.profileForCurrentMechanic();
    }

    @PutMapping
    public ShopProfileForm update(@Valid @RequestBody ShopProfileForm form) {
        return shopProfileService.updateProfileForCurrentMechanic(form);
    }
}
