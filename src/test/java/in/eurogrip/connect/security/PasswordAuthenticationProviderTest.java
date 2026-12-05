package in.eurogrip.connect.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.github.benmanes.caffeine.cache.Ticker;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.service.AccountService;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;

@ExtendWith(MockitoExtension.class)
class PasswordAuthenticationProviderTest {

    private static final String PHONE = "+919000000001";

    private final AtomicLong clock = new AtomicLong();
    private final Ticker ticker = clock::get;

    @Mock
    private AccountService accounts;

    @Test
    void signsInAnAccountWithoutKeepingThePassword() {
        when(accounts.signIn(PHONE, "right")).thenReturn(Optional.of(new ShopUser(PHONE, UserRole.MECHANIC)));

        Authentication result = provider().authenticate(attempt("right"));

        assertEquals(PHONE, ((ShopPrincipal) result.getPrincipal()).phoneNumber());
        assertEquals("ROLE_MECHANIC",
                result.getAuthorities().stream().map(GrantedAuthority::getAuthority).findFirst().orElseThrow());
        assertNull(result.getCredentials());
    }

    @Test
    void blocksANumberAfterFiveWrongPasswordsUntilTheWaitIsOver() {
        when(accounts.signIn(PHONE, "wrong")).thenReturn(Optional.empty());
        PasswordAuthenticationProvider provider = provider();

        for (int tries = 0; tries < LoginAttemptLimiter.MAXIMUM_ATTEMPTS; tries++) {
            assertThrows(BadCredentialsException.class, () -> provider.authenticate(attempt("wrong")));
        }
        assertThrows(TooManyAttemptsException.class, () -> provider.authenticate(attempt("wrong")));
        verify(accounts, times(5)).signIn(PHONE, "wrong");

        clock.addAndGet(LoginAttemptLimiter.WINDOW.toNanos() + 1);

        assertThrows(BadCredentialsException.class, () -> provider.authenticate(attempt("wrong")));
    }

    @Test
    void aSuccessfulSignInClearsTheCount() {
        when(accounts.signIn(PHONE, "wrong")).thenReturn(Optional.empty());
        when(accounts.signIn(PHONE, "right")).thenReturn(Optional.of(new ShopUser(PHONE, UserRole.MECHANIC)));
        PasswordAuthenticationProvider provider = provider();

        for (int round = 0; round < 3; round++) {
            for (int tries = 0; tries < 4; tries++) {
                assertThrows(BadCredentialsException.class, () -> provider.authenticate(attempt("wrong")));
            }
            provider.authenticate(attempt("right"));
        }
    }

    private PasswordAuthenticationProvider provider() {
        return new PasswordAuthenticationProvider(accounts, new LoginAttemptLimiter(ticker));
    }

    private static Authentication attempt(String password) {
        return UsernamePasswordAuthenticationToken.unauthenticated(PHONE, password);
    }
}
