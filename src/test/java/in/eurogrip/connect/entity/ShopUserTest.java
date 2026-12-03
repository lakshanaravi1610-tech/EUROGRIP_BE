package in.eurogrip.connect.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ShopUserTest {

    @Test
    void createsStableRandomReferralCodeWhenPersisted() {
        ShopUser user = new ShopUser("+919876543210", UserRole.MECHANIC);

        user.setCreatedAtIfMissing();
        String referralCode = user.getReferralCode();
        user.setCreatedAtIfMissing();

        assertNotNull(referralCode);
        assertTrue(referralCode.matches("[a-f0-9]{32}"));
        assertEquals(referralCode, user.getReferralCode());
        assertNotNull(user.getCreatedAt());
    }
}
