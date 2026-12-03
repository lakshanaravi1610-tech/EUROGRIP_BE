package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.ShopUser;

public record VerifiedPhoneAccount(ShopUser user, boolean newlyRegistered) {
}
