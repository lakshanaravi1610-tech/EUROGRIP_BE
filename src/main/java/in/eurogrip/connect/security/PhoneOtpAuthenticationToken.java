package in.eurogrip.connect.security;

import in.eurogrip.connect.entity.UserRole;
import java.util.Collection;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

public class PhoneOtpAuthenticationToken extends AbstractAuthenticationToken {

    private final String phoneNumber;
    private final String oneTimeCode;
    private final UserRole requestedRole;
    private final Object principal;

    public PhoneOtpAuthenticationToken(String phoneNumber, String oneTimeCode, UserRole requestedRole) {
        super(null);
        this.phoneNumber = phoneNumber;
        this.oneTimeCode = oneTimeCode;
        this.requestedRole = requestedRole;
        this.principal = phoneNumber;
        setAuthenticated(false);
    }

    private PhoneOtpAuthenticationToken(
            Object principal, Collection<? extends GrantedAuthority> authorities) {
        super(authorities);
        this.phoneNumber = null;
        this.oneTimeCode = null;
        this.requestedRole = null;
        this.principal = principal;
        setAuthenticated(true);
    }

    static PhoneOtpAuthenticationToken authenticated(
            Object principal, Collection<? extends GrantedAuthority> authorities) {
        return new PhoneOtpAuthenticationToken(principal, authorities);
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public UserRole getRequestedRole() {
        return requestedRole;
    }

    @Override
    public Object getCredentials() {
        return oneTimeCode;
    }

    @Override
    public Object getPrincipal() {
        return principal;
    }

    @Override
    public String getName() {
        return principal instanceof ShopPrincipal shopPrincipal
                ? shopPrincipal.phoneNumber()
                : String.valueOf(principal);
    }
}
