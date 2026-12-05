package in.eurogrip.connect.security;

import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.service.AccountService;
import java.util.List;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

/** Checks a normalized mobile number and its password. */
@Component
public class PasswordAuthenticationProvider implements AuthenticationProvider {

    private final AccountService accounts;
    private final LoginAttemptLimiter limiter;

    public PasswordAuthenticationProvider(AccountService accounts, LoginAttemptLimiter limiter) {
        this.accounts = accounts;
        this.limiter = limiter;
    }

    /** The authentication kept in the session. It does not carry the password. */
    public static Authentication signedIn(ShopUser user, boolean newlyRegistered) {
        return UsernamePasswordAuthenticationToken.authenticated(
                new ShopPrincipal(user.getId(), user.getPhoneNumber(), user.getRole(), newlyRegistered),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        String phone = authentication.getName();
        if (!limiter.tryAttempt(phone)) {
            throw new TooManyAttemptsException();
        }
        ShopUser user = accounts.signIn(phone, (String) authentication.getCredentials())
                .orElseThrow(() -> new BadCredentialsException("The mobile number or password is not correct."));
        limiter.succeeded(phone);
        return signedIn(user, false);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
