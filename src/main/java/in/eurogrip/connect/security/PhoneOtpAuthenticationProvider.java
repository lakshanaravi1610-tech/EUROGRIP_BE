package in.eurogrip.connect.security;

import in.eurogrip.connect.dto.VerifiedPhoneAccount;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.service.PhoneOtpService;
import java.util.List;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

@Component
public class PhoneOtpAuthenticationProvider implements AuthenticationProvider {

    private final PhoneOtpService phoneOtpService;

    public PhoneOtpAuthenticationProvider(PhoneOtpService phoneOtpService) {
        this.phoneOtpService = phoneOtpService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) {
        PhoneOtpAuthenticationToken token = (PhoneOtpAuthenticationToken) authentication;
        try {
            VerifiedPhoneAccount verifiedAccount = phoneOtpService.verifyCode(
                    token.getPhoneNumber(), token.getCredentials().toString(), token.getRequestedRole());
            ShopUser user = verifiedAccount.user();
            return PhoneOtpAuthenticationToken.authenticated(
                    new ShopPrincipal(
                            user.getId(),
                            user.getPhoneNumber(),
                            user.getRole(),
                            verifiedAccount.newlyRegistered()),
                    List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name())));
        } catch (OtpAuthenticationException exception) {
            throw new BadCredentialsException(exception.getMessage(), exception);
        }
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return PhoneOtpAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
