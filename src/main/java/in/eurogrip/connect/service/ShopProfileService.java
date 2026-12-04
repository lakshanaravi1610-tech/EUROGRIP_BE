package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.ShopProfileForm;
import in.eurogrip.connect.entity.Shop;
import in.eurogrip.connect.repository.ShopRepository;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShopProfileService {

    private final ShopRepository shops;
    private final ShopUserRepository users;
    private final RlsContextService rlsContext;

    public ShopProfileService(ShopRepository shops, ShopUserRepository users, RlsContextService rlsContext) {
        this.shops = shops;
        this.users = users;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public ShopProfileForm profileForCurrentMechanic() {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        return ShopProfileForm.from(findOrCreateProfile(principal));
    }

    @Transactional
    public ShopProfileForm updateProfileForCurrentMechanic(ShopProfileForm form) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        Shop shop = findOrCreateProfile(principal);
        shop.updateProfile(form.getName(), form.getCity(), form.getState());
        return ShopProfileForm.from(shop);
    }

    private Shop findOrCreateProfile(ShopPrincipal principal) {
        return shops.findByOwner_Id(principal.userId()).orElseGet(() -> {
            String phone = principal.phoneNumber();
            String shopName = "Shop " + phone.substring(Math.max(0, phone.length() - 4));
            return shops.save(new Shop(shopName, users.getReferenceById(principal.userId())));
        });
    }
}
