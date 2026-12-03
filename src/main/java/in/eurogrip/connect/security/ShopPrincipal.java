package in.eurogrip.connect.security;

import in.eurogrip.connect.entity.UserRole;
import java.io.Serializable;
import java.util.UUID;

public record ShopPrincipal(
        UUID userId,
        String phoneNumber,
        UserRole role,
        boolean newlyRegistered) implements Serializable {

    public ShopPrincipal(UUID userId, String phoneNumber, UserRole role) {
        this(userId, phoneNumber, role, false);
    }
}
