package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopReferralRepository;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.jdbc.core.JdbcTemplate;

@ExtendWith(MockitoExtension.class)
class ShopReferralServiceTest {

    @Mock
    private ShopUserRepository users;

    @Mock
    private ShopReferralRepository referrals;

    @Mock
    private JdbcTemplate jdbcTemplate;

    @Mock
    private RlsContextService rlsContext;

    @InjectMocks
    private ShopReferralService service;

    @Test
    void returnsOnlyTheCurrentMechanicsReferralCodeAndVerifiedCount() {
        UUID userId = UUID.randomUUID();
        ShopPrincipal principal = new ShopPrincipal(userId, "+919876543210", UserRole.MECHANIC);
        ShopUser user = org.mockito.Mockito.mock(ShopUser.class);
        when(user.getReferralCode()).thenReturn("0123456789abcdef0123456789abcdef");
        when(rlsContext.setCurrentUserContext("MECHANIC")).thenReturn(principal);
        when(users.findById(userId)).thenReturn(Optional.of(user));
        when(referrals.countByReferrer_Id(userId)).thenReturn(4L);

        var summary = service.summaryForCurrentMechanic();

        assertEquals("0123456789abcdef0123456789abcdef", summary.referralCode());
        assertEquals(4, summary.verifiedSignups());
    }

    @Test
    void rejectsMalformedInviteCodeBeforeDatabaseCall() {
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(UUID.randomUUID(), "+919876543210", UserRole.MECHANIC));

        assertFalse(service.recordVerifiedSignup("not-a-code"));

        verify(jdbcTemplate, never()).queryForObject(anyString(), eq(Boolean.class), anyString());
    }

    @Test
    void delegatesSignupAttributionToGuardedDatabaseFunction() {
        String referralCode = "0123456789abcdef0123456789abcdef";
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(UUID.randomUUID(), "+919876543210", UserRole.MECHANIC));
        when(jdbcTemplate.queryForObject(
                eq("select public.record_verified_shop_referral(?)"), eq(Boolean.class), eq(referralCode)))
                .thenReturn(true);

        assertTrue(service.recordVerifiedSignup(referralCode));
    }
}
