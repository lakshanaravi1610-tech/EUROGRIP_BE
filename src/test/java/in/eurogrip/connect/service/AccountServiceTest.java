package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopUserRepository;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class AccountServiceTest {

    private static final String SHOP = "+919000000001";
    private static final String ADMIN = "+919876543210";
    private static final String PASSWORD = "shop-password";
    private static final String ADMIN_PASSWORD = "admin-password";

    private final PasswordEncoder encoder = new BCryptPasswordEncoder(4);

    @Mock
    private ShopUserRepository users;

    @Test
    void registersAShopAndStoresOnlyAHashOfThePassword() {
        when(users.findByPhoneNumber(SHOP)).thenReturn(Optional.empty());
        when(users.saveAndFlush(any(ShopUser.class))).thenAnswer(call -> call.getArgument(0));

        ShopUser user = service(ADMIN_PASSWORD).register(SHOP, PASSWORD);

        assertEquals(UserRole.MECHANIC, user.getRole());
        assertNotEquals(PASSWORD, user.getPasswordHash());
        assertTrue(encoder.matches(PASSWORD, user.getPasswordHash()));
    }

    @Test
    void refusesANumberThatAlreadyHasAnAccount() {
        when(users.findByPhoneNumber(SHOP)).thenReturn(Optional.of(shop(null)));

        assertThrows(AccountService.PhoneTakenException.class, () -> service("").register(SHOP, PASSWORD));

        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void nobodyCanSignUpWithAnAdminNumber() {
        assertThrows(AccountService.PhoneTakenException.class, () -> service("").register(ADMIN, PASSWORD));

        verify(users, never()).saveAndFlush(any());
    }

    @Test
    void refusesPasswordsThatAreTooShortOrTooLong() {
        AccountService service = service("");

        assertEquals("auth.passwordTooShort", problem(service, "seven77"));
        assertEquals("auth.passwordTooShort", problem(service, "         "));
        assertEquals("auth.passwordTooShort", problem(service, null));
        assertEquals("auth.passwordTooLong", problem(service, "x".repeat(73)));
        assertEquals("auth.passwordTooLong", problem(service, "ப".repeat(25)));
    }

    @Test
    void signsInWithTheRightPasswordOnly() {
        ShopUser user = shop(encoder.encode(PASSWORD));
        when(users.findByPhoneNumber(SHOP)).thenReturn(Optional.of(user));
        AccountService service = service("");

        assertEquals(Optional.of(user), service.signIn(SHOP, PASSWORD));
        assertTrue(service.signIn(SHOP, "123456").isEmpty());
        assertTrue(service.signIn(SHOP, null).isEmpty());
    }

    @Test
    void anAccountWithoutAPasswordCannotSignIn() {
        when(users.findByPhoneNumber(SHOP)).thenReturn(Optional.of(shop(null)));

        assertTrue(service("").signIn(SHOP, PASSWORD).isEmpty());
    }

    @Test
    void anUnknownNumberDoesNotCreateAnAccountBySigningIn() {
        when(users.findByPhoneNumber(SHOP)).thenReturn(Optional.empty());

        assertTrue(service("").signIn(SHOP, PASSWORD).isEmpty());

        verify(users, never()).save(any());
    }

    @Test
    void theConfiguredAdminPasswordSignsAnAdminIn() {
        when(users.findByPhoneNumber(ADMIN)).thenReturn(Optional.empty());
        when(users.save(any(ShopUser.class))).thenAnswer(call -> call.getArgument(0));

        ShopUser admin = service(ADMIN_PASSWORD).signIn(ADMIN, ADMIN_PASSWORD).orElseThrow();

        assertEquals(UserRole.ADMIN, admin.getRole());
    }

    @Test
    void aWrongOrUnsetAdminPasswordSignsNobodyIn() {
        assertTrue(service(ADMIN_PASSWORD).signIn(ADMIN, PASSWORD).isEmpty());
        assertTrue(service("").signIn(ADMIN, "").isEmpty());
        assertTrue(service("").signIn(ADMIN, ADMIN_PASSWORD).isEmpty());

        verify(users, never()).save(any());
    }

    @Test
    void anAdminAccountWhoseNumberWasRemovedCannotSignIn() {
        ShopUser former = new ShopUser(SHOP, UserRole.ADMIN);
        former.setPasswordHash(encoder.encode(PASSWORD));
        when(users.findByPhoneNumber(SHOP)).thenReturn(Optional.of(former));

        assertTrue(service(ADMIN_PASSWORD).signIn(SHOP, PASSWORD).isEmpty());
    }

    @Test
    void refusesToStartWithAWeakAdminPassword() {
        assertThrows(IllegalStateException.class, () -> service("123456"));
    }

    private AccountService service(String adminPassword) {
        return new AccountService(users, encoder, " 9876543210 ", adminPassword);
    }

    private static ShopUser shop(String passwordHash) {
        ShopUser user = new ShopUser(SHOP, UserRole.MECHANIC);
        user.setPasswordHash(passwordHash);
        return user;
    }

    private static String problem(AccountService service, String password) {
        return assertThrows(AccountService.InvalidPasswordException.class,
                () -> service.register(SHOP, password)).code();
    }
}
