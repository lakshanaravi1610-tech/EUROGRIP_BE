package in.eurogrip.connect.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.ApiError;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.security.PasswordAuthenticationProvider;
import in.eurogrip.connect.security.TooManyAttemptsException;
import in.eurogrip.connect.service.AccountService;
import in.eurogrip.connect.service.ShopReferralService;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;

@ExtendWith(MockitoExtension.class)
class AuthApiControllerTest {

    private static final String PHONE = "+919000000001";
    private static final String PASSWORD = "shop-password";
    private static final String REFERRAL = "0123456789abcdef0123456789abcdef";

    @Mock
    private AccountService accounts;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private SecurityContextRepository securityContextRepository;

    @Mock
    private SessionAuthenticationStrategy sessionAuthenticationStrategy;

    @Mock
    private ShopReferralService referralService;

    @InjectMocks
    private AuthApiController controller;

    private final MockHttpServletRequest request = new MockHttpServletRequest();
    private final MockHttpServletResponse response = new MockHttpServletResponse();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void signingUpCreatesTheAccountAndSignsItIn() {
        when(accounts.register(PHONE, PASSWORD)).thenReturn(new ShopUser(PHONE, UserRole.MECHANIC));

        ResponseEntity<?> result = signUp("90000 00001", null);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals(UserRole.MECHANIC, ((AuthApiController.CurrentUser) result.getBody()).role());
        assertNull(referralResult(result));
        verify(sessionAuthenticationStrategy).onAuthentication(any(), any(), any());
        verify(securityContextRepository).saveContext(any(), any(), any());
    }

    @Test
    void signUpRejectsAnInvalidPhoneNumber() {
        assertError(HttpStatus.BAD_REQUEST, "auth.phoneInvalid", signUp("12345", null));
        verify(accounts, never()).register(anyString(), anyString());
    }

    @Test
    void signUpRejectsAMalformedInvitationCode() {
        assertError(HttpStatus.BAD_REQUEST, "referral.invalid", signUp(PHONE, "not-a-code"));
        verify(accounts, never()).register(anyString(), anyString());
    }

    @Test
    void signUpExplainsAWeakPassword() {
        when(accounts.register(PHONE, PASSWORD))
                .thenThrow(new AccountService.InvalidPasswordException("auth.passwordTooShort"));

        assertError(HttpStatus.BAD_REQUEST, "auth.passwordTooShort", signUp(PHONE, null));
    }

    @Test
    void signUpReportsATakenNumberEvenWhenTwoArriveTogether() {
        when(accounts.register(PHONE, PASSWORD))
                .thenThrow(new AccountService.PhoneTakenException())
                .thenThrow(new DataIntegrityViolationException("duplicate"));

        assertError(HttpStatus.CONFLICT, "auth.phoneTaken", signUp(PHONE, null));
        assertError(HttpStatus.CONFLICT, "auth.phoneTaken", signUp(PHONE, null));
        verify(securityContextRepository, never()).saveContext(any(), any(), any());
    }

    @Test
    void creditsTheInvitationForTheNewShop() {
        when(accounts.register(PHONE, PASSWORD)).thenReturn(new ShopUser(PHONE, UserRole.MECHANIC));
        when(referralService.recordVerifiedSignup(REFERRAL)).thenReturn(true);

        assertEquals("credited", referralResult(signUp(PHONE, REFERRAL.toUpperCase())));
    }

    @Test
    void staysSignedUpWhenTheInvitationCannotBeStored() {
        when(accounts.register(PHONE, PASSWORD)).thenReturn(new ShopUser(PHONE, UserRole.MECHANIC));
        when(referralService.recordVerifiedSignup(REFERRAL))
                .thenThrow(new DataAccessResourceFailureException("database down"));

        ResponseEntity<?> result = signUp(PHONE, REFERRAL);

        assertEquals(HttpStatus.CREATED, result.getStatusCode());
        assertEquals("error", referralResult(result));
    }

    @Test
    void signsInWithAPassword() {
        when(authenticationManager.authenticate(any()))
                .thenReturn(PasswordAuthenticationProvider.signedIn(new ShopUser(PHONE, UserRole.ADMIN), false));

        ResponseEntity<?> result = signIn(PHONE);

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals(UserRole.ADMIN, ((AuthApiController.CurrentUser) result.getBody()).role());
        verify(securityContextRepository).saveContext(any(), any(), any());
        verify(referralService, never()).recordVerifiedSignup(anyString());
    }

    @Test
    void doesNotSignInWithAWrongPassword() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("no"));

        assertError(HttpStatus.UNAUTHORIZED, "auth.badCredentials", signIn(PHONE));
        verify(securityContextRepository, never()).saveContext(any(), any(), any());
    }

    @Test
    void saysWhenThereHaveBeenTooManyAttempts() {
        when(authenticationManager.authenticate(any())).thenThrow(new TooManyAttemptsException());

        assertError(HttpStatus.TOO_MANY_REQUESTS, "auth.tooManyAttempts", signIn(PHONE));
    }

    @Test
    void signInRejectsAnInvalidPhoneNumber() {
        assertError(HttpStatus.BAD_REQUEST, "auth.phoneInvalid", signIn("abc"));
        verify(authenticationManager, never()).authenticate(any());
    }

    private ResponseEntity<?> signUp(String phone, String referralCode) {
        return controller.signUp(new AuthApiController.SignUpRequest(phone, PASSWORD, referralCode), request, response);
    }

    private ResponseEntity<?> signIn(String phone) {
        return controller.signIn(new AuthApiController.SignInRequest(phone, PASSWORD), request, response);
    }

    private static void assertError(HttpStatus status, String code, ResponseEntity<?> result) {
        assertEquals(status, result.getStatusCode());
        assertEquals(List.of(code), ((ApiError) result.getBody()).errors());
    }

    private static String referralResult(ResponseEntity<?> result) {
        return ((AuthApiController.CurrentUser) result.getBody()).referralResult();
    }
}
