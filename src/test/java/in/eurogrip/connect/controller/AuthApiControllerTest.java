package in.eurogrip.connect.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.ApiError;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.security.LoginRoleMismatchException;
import in.eurogrip.connect.security.OtpAuthenticationException;
import in.eurogrip.connect.security.PhoneOtpAuthenticationToken;
import in.eurogrip.connect.security.ShopPrincipal;
import in.eurogrip.connect.service.PhoneOtpService;
import in.eurogrip.connect.service.ShopReferralService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;

@ExtendWith(MockitoExtension.class)
class AuthApiControllerTest {

    private static final String PHONE = "+919876543210";
    private static final String REFERRAL = "0123456789abcdef0123456789abcdef";

    @Mock
    private PhoneOtpService phoneOtpService;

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
    void requiresAnExplicitRoleBeforeSendingACode() {
        ResponseEntity<?> result = requestCode(null, null);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        verify(phoneOtpService, never()).requestCode(anyString());
    }

    @Test
    void rejectsAnInvalidPhoneNumber() {
        ResponseEntity<?> result = controller.requestOtp(
                new AuthApiController.OtpRequest("12345", UserRole.MECHANIC, null), request);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        verify(phoneOtpService, never()).requestCode(anyString());
    }

    @Test
    void rejectsAMalformedInvitationCode() {
        ResponseEntity<?> result = requestCode(UserRole.MECHANIC, "not-a-code");

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals(List.of("referral.invalid"), ((ApiError) result.getBody()).errors());
        verify(phoneOtpService, never()).requestCode(anyString());
    }

    @Test
    void reportsAFailureToSendTheCode() {
        doThrow(new OtpAuthenticationException("We could not send a code."))
                .when(phoneOtpService).requestCode(PHONE);

        ResponseEntity<?> result = requestCode(UserRole.MECHANIC, null);

        assertEquals(HttpStatus.BAD_REQUEST, result.getStatusCode());
        assertEquals("We could not send a code.", ((ApiError) result.getBody()).message());
    }

    @Test
    void refusesToVerifyWithoutARequestedCode() {
        assertEquals(HttpStatus.BAD_REQUEST, verifyCode("123456").getStatusCode());
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void refusesACodeThatIsNotSixDigits() {
        requestCode(UserRole.MECHANIC, null);

        assertEquals(HttpStatus.BAD_REQUEST, verifyCode("12ab").getStatusCode());
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    void keepsThePendingSignInAfterAWrongCode() {
        requestCode(UserRole.MECHANIC, null);
        when(authenticationManager.authenticate(any(PhoneOtpAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("That code is not correct."));

        assertEquals(HttpStatus.UNAUTHORIZED, verifyCode("000000").getStatusCode());
        assertNotNull(request.getSession().getAttribute("apiPendingPhone"));
        verify(securityContextRepository, never()).saveContext(any(), any(), any());
    }

    @Test
    void doesNotSignInWhenTheAccountDoesNotMatchTheChosenRole() {
        requestCode(UserRole.ADMIN, null);
        when(authenticationManager.authenticate(any(PhoneOtpAuthenticationToken.class)))
                .thenThrow(new LoginRoleMismatchException());

        assertRoleMismatch(verifyCode("123456"));
    }

    @Test
    void doesNotSignInWhenTheReturnedPrincipalHasAnotherRole() {
        requestCode(UserRole.ADMIN, null);
        authenticatesAs(new ShopPrincipal(UUID.randomUUID(), PHONE, UserRole.MECHANIC));

        assertRoleMismatch(verifyCode("123456"));
    }

    @Test
    void savesTheSecurityContextAfterAValidCode() {
        requestCode(UserRole.MECHANIC, null);
        authenticatesAs(new ShopPrincipal(UUID.randomUUID(), PHONE, UserRole.MECHANIC));

        ResponseEntity<?> result = verifyCode("123456");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertNull(((AuthApiController.CurrentUser) result.getBody()).referralResult());
        assertNull(request.getSession().getAttribute("apiPendingPhone"));
        verify(sessionAuthenticationStrategy).onAuthentication(any(), any(), any());
        verify(securityContextRepository).saveContext(any(), any(), any());
    }

    @Test
    void creditsTheInvitationForANewMechanic() {
        requestCode(UserRole.MECHANIC, REFERRAL.toUpperCase());
        authenticatesAs(new ShopPrincipal(UUID.randomUUID(), PHONE, UserRole.MECHANIC, true));
        when(referralService.recordVerifiedSignup(REFERRAL)).thenReturn(true);

        assertEquals("credited", referralResult(verifyCode("123456")));
    }

    @Test
    void doesNotCreditAnInvitationForAnExistingAccount() {
        requestCode(UserRole.MECHANIC, REFERRAL);
        authenticatesAs(new ShopPrincipal(UUID.randomUUID(), PHONE, UserRole.MECHANIC));

        assertNull(referralResult(verifyCode("123456")));
        verify(referralService, never()).recordVerifiedSignup(anyString());
    }

    @Test
    void staysSignedInWhenTheInvitationCannotBeStored() {
        requestCode(UserRole.MECHANIC, REFERRAL);
        authenticatesAs(new ShopPrincipal(UUID.randomUUID(), PHONE, UserRole.MECHANIC, true));
        when(referralService.recordVerifiedSignup(REFERRAL))
                .thenThrow(new DataAccessResourceFailureException("database down"));

        ResponseEntity<?> result = verifyCode("123456");

        assertEquals(HttpStatus.OK, result.getStatusCode());
        assertEquals("error", referralResult(result));
    }

    private ResponseEntity<?> requestCode(UserRole role, String referralCode) {
        return controller.requestOtp(new AuthApiController.OtpRequest(PHONE, role, referralCode), request);
    }

    private ResponseEntity<?> verifyCode(String code) {
        return controller.verifyOtp(new AuthApiController.OtpVerification(code), request, response);
    }

    private void authenticatesAs(ShopPrincipal principal) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(principal);
        when(authenticationManager.authenticate(any(PhoneOtpAuthenticationToken.class)))
                .thenReturn(authentication);
    }

    private void assertRoleMismatch(ResponseEntity<?> result) {
        assertEquals(HttpStatus.UNAUTHORIZED, result.getStatusCode());
        assertEquals(List.of("auth.roleMismatch"), ((ApiError) result.getBody()).errors());
        assertNull(request.getSession().getAttribute("apiPendingRole"));
        verify(sessionAuthenticationStrategy, never()).onAuthentication(any(), any(), any());
        verify(securityContextRepository, never()).saveContext(any(), any(), any());
    }

    private static String referralResult(ResponseEntity<?> result) {
        return ((AuthApiController.CurrentUser) result.getBody()).referralResult();
    }
}
