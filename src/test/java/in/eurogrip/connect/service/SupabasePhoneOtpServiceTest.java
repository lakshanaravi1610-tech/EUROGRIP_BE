package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.config.SupabaseAuthProperties;
import in.eurogrip.connect.dto.VerifiedPhoneAccount;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.security.LoginRoleMismatchException;
import in.eurogrip.connect.security.OtpAuthenticationException;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SupabasePhoneOtpServiceTest {

    @Mock
    private ShopUserRepository users;

    @Test
    void developmentCodeCreatesMechanicAccount() {
        SupabasePhoneOtpService service = newService();
        when(users.findByPhoneNumber("+919876543210")).thenReturn(Optional.empty());
        when(users.save(any(ShopUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VerifiedPhoneAccount verified = service.verifyCode(
                "+919876543210", "123456", UserRole.MECHANIC);

        assertEquals(UserRole.MECHANIC, verified.user().getRole());
        org.junit.jupiter.api.Assertions.assertTrue(verified.newlyRegistered());
        verify(users).save(any(ShopUser.class));
    }

    @Test
    void existingAccountIsNotMarkedAsNewlyRegistered() {
        SupabasePhoneOtpService service = newService();
        ShopUser existing = new ShopUser("+919876543210", UserRole.MECHANIC);
        when(users.findByPhoneNumber("+919876543210")).thenReturn(Optional.of(existing));

        VerifiedPhoneAccount verified = service.verifyCode(
                "+919876543210", "123456", UserRole.MECHANIC);

        assertEquals(existing, verified.user());
        org.junit.jupiter.api.Assertions.assertFalse(verified.newlyRegistered());
        verify(users, never()).save(any(ShopUser.class));
    }

    @Test
    void invalidDevelopmentCodeDoesNotLookUpOrCreateAccount() {
        SupabasePhoneOtpService service = newService();

        assertThrows(OtpAuthenticationException.class,
                () -> service.verifyCode("+919876543210", "000000", UserRole.MECHANIC));

        verify(users, never()).findByPhoneNumber(any());
        verify(users, never()).save(any(ShopUser.class));
    }

    @Test
    void wrongRoleChoiceDoesNotCreateAnAccount() {
        SupabasePhoneOtpService service = newService("");
        when(users.findByPhoneNumber("+919876543210")).thenReturn(Optional.empty());

        assertThrows(LoginRoleMismatchException.class,
                () -> service.verifyCode("+919876543210", "123456", UserRole.ADMIN));

        verify(users, never()).save(any(ShopUser.class));
    }

    @Test
    void configuredAdminCanVerifyOnlyThroughAdminEntry() {
        SupabasePhoneOtpService service = newService("+919876543210");
        when(users.findByPhoneNumber("+919876543210")).thenReturn(Optional.empty());
        when(users.save(any(ShopUser.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VerifiedPhoneAccount verified = service.verifyCode(
                "+919876543210", "123456", UserRole.ADMIN);

        assertEquals(UserRole.ADMIN, verified.user().getRole());
        verify(users).save(any(ShopUser.class));
    }

    @Test
    void existingAdminCannotUseMechanicEntry() {
        SupabasePhoneOtpService service = newService("");
        ShopUser existingAdmin = new ShopUser("+919876543210", UserRole.ADMIN);
        when(users.findByPhoneNumber("+919876543210")).thenReturn(Optional.of(existingAdmin));

        assertThrows(LoginRoleMismatchException.class,
                () -> service.verifyCode("+919876543210", "123456", UserRole.MECHANIC));

        verify(users, never()).save(any(ShopUser.class));
    }

    private SupabasePhoneOtpService newService() {
        return newService("");
    }

    private SupabasePhoneOtpService newService(String adminPhones) {
        return new SupabasePhoneOtpService(new SupabaseAuthProperties(), users, adminPhones);
    }
}
