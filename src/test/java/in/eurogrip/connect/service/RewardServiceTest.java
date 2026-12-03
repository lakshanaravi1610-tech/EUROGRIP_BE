package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.entity.Reward;
import in.eurogrip.connect.entity.RewardCategory;
import in.eurogrip.connect.entity.RewardRedemption;
import in.eurogrip.connect.entity.RewardStatus;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.RewardRedemptionRepository;
import in.eurogrip.connect.repository.RewardRepository;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.TyreSaleRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RewardServiceTest {

    @Mock
    private RewardRepository rewards;

    @Mock
    private RewardRedemptionRepository redemptions;

    @Mock
    private ShopUserRepository users;

    @Mock
    private TyreSaleRepository sales;

    @Mock
    private RlsContextService rlsContext;

    @InjectMocks
    private RewardService service;

    @Test
    void redemptionReservesPointsAndStockUnderTheAccountLock() {
        UUID userId = UUID.randomUUID();
        UUID rewardId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        Reward reward = new Reward("Repair kit", "Tyre repair tools", RewardCategory.TOOLS, 200, 1, true);
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(users.findByIdForUpdate(userId)).thenReturn(Optional.of(owner));
        when(rewards.findByIdForUpdate(rewardId)).thenReturn(Optional.of(reward));
        when(sales.sumPointsByOwner(userId)).thenReturn(1000L);
        when(redemptions.sumCommittedPointsByOwner(userId, java.util.List.of(
                RewardStatus.PENDING, RewardStatus.FULFILLED))).thenReturn(300L);
        when(redemptions.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.requestRedemption(rewardId);

        assertEquals(200L, response.pointsSpent());
        assertEquals(RewardStatus.PENDING, response.status());
        assertEquals(0, reward.getStockQuantity());
        verify(users).findByIdForUpdate(userId);
    }

    @Test
    void insufficientPointsDoNotReserveStockOrCreateARequest() {
        UUID userId = UUID.randomUUID();
        UUID rewardId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        Reward reward = new Reward("Repair kit", "Tyre repair tools", RewardCategory.TOOLS, 200, 2, true);
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(users.findByIdForUpdate(userId)).thenReturn(Optional.of(owner));
        when(rewards.findByIdForUpdate(rewardId)).thenReturn(Optional.of(reward));
        when(sales.sumPointsByOwner(userId)).thenReturn(500L);
        when(redemptions.sumCommittedPointsByOwner(userId, java.util.List.of(
                RewardStatus.PENDING, RewardStatus.FULFILLED))).thenReturn(400L);

        assertThrows(ResponseStatusException.class, () -> service.requestRedemption(rewardId));

        assertEquals(2, reward.getStockQuantity());
        verify(redemptions, never()).save(any());
    }

    @Test
    void adminCancellationReturnsTheReservedRewardStock() {
        UUID userId = UUID.randomUUID();
        UUID rewardId = UUID.randomUUID();
        UUID redemptionId = UUID.randomUUID();
        ShopUser owner = mock(ShopUser.class);
        Reward reward = mock(Reward.class);
        when(owner.getId()).thenReturn(userId);
        when(reward.getId()).thenReturn(rewardId);
        when(reward.getName()).thenReturn("Repair kit");
        when(reward.getCategory()).thenReturn(RewardCategory.TOOLS);
        when(reward.getPointsCost()).thenReturn(200L);
        RewardRedemption redemption = new RewardRedemption(owner, reward);
        when(rlsContext.setCurrentUserContext("ADMIN"))
                .thenReturn(new ShopPrincipal(userId, "+919876543210", UserRole.ADMIN));
        when(redemptions.findById(redemptionId)).thenReturn(Optional.of(redemption));
        when(redemptions.findByIdForUpdate(redemptionId)).thenReturn(Optional.of(redemption));
        when(users.findByIdForUpdate(userId)).thenReturn(Optional.of(owner));
        when(rewards.findByIdForUpdate(rewardId)).thenReturn(Optional.of(reward));

        service.cancelForAdmin(redemptionId);

        assertEquals(RewardStatus.CANCELLED, redemption.getStatus());
        verify(reward).returnOne();
    }
}
