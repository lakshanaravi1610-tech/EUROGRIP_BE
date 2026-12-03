package in.eurogrip.connect.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RewardRedemptionTest {

    @Test
    void redemptionCanOnlyBeFulfilledOrCancelledOnce() {
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        Reward reward = new Reward("Shop board", "Branded shop board", RewardCategory.MERCHANDISE, 500, 1, true);
        RewardRedemption redemption = new RewardRedemption(owner, reward);

        redemption.fulfill();

        assertEquals(RewardStatus.FULFILLED, redemption.getStatus());
        assertThrows(IllegalStateException.class, redemption::cancel);
    }
}
