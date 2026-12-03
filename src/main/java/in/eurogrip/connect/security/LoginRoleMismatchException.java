package in.eurogrip.connect.security;

import org.springframework.security.core.AuthenticationException;

public class LoginRoleMismatchException extends AuthenticationException {

    public LoginRoleMismatchException() {
        super("The selected sign-in option does not match this account.");
    }
}
