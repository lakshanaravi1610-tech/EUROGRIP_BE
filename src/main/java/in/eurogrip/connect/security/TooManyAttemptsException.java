package in.eurogrip.connect.security;

import org.springframework.security.core.AuthenticationException;

public class TooManyAttemptsException extends AuthenticationException {

    public TooManyAttemptsException() {
        super("Too many attempts. Wait 15 minutes and try again.");
    }
}
