package in.eurogrip.connect.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.security.PhoneOtpAuthenticationToken;
import in.eurogrip.connect.security.ShopPrincipal;
import in.eurogrip.connect.service.PhoneOtpService;
import in.eurogrip.connect.service.ShopReferralService;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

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
    private AuthController controller;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void requiresAnExplicitRoleChoiceBeforeSendingOtp() {
        ExtendedModelMap model = new ExtendedModelMap();

        String view = controller.requestOtp(
                "+919876543210", null, null, new MockHttpServletRequest(), model);

        assertEquals("login", view);
        assertTrue((Boolean) model.get("loginRoleError"));
        verify(phoneOtpService, never()).requestCode(any());
    }

    @Test
    void doesNotCreateASessionWhenVerifiedAccountDoesNotMatchChosenRole() {
        String phoneNumber = "+919876543210";
        MockHttpServletRequest request = new MockHttpServletRequest();
        ExtendedModelMap requestModel = new ExtendedModelMap();
        String otpView = controller.requestOtp(phoneNumber, "ADMIN", null, request, requestModel);

        assertEquals("verify-otp", otpView);
        assertEquals(UserRole.ADMIN, request.getSession().getAttribute("pendingLoginRole"));

        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(
                new ShopPrincipal(UUID.randomUUID(), phoneNumber, UserRole.MECHANIC));
        when(authenticationManager.authenticate(any(PhoneOtpAuthenticationToken.class)))
                .thenReturn(authentication);

        ExtendedModelMap verifyModel = new ExtendedModelMap();
        String view = controller.verifyOtp(
                "123456",
                request,
                new MockHttpServletResponse(),
                verifyModel,
                new RedirectAttributesModelMap());

        assertEquals("login", view);
        assertTrue((Boolean) verifyModel.get("loginRoleError"));
        assertNull(request.getSession().getAttribute("pendingLoginRole"));
        verify(securityContextRepository, never()).saveContext(any(), any(), any());
        verify(sessionAuthenticationStrategy, never()).onAuthentication(any(), any(), any());
    }

    @Test
    void savesSecurityContextWhenVerifiedAccountMatchesChosenRole() {
        String phoneNumber = "+919876543210";
        MockHttpServletRequest request = new MockHttpServletRequest();
        assertEquals(
                "verify-otp",
                controller.requestOtp(phoneNumber, "MECHANIC", null, request, new ExtendedModelMap()));

        Authentication authentication = org.mockito.Mockito.mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(
                new ShopPrincipal(UUID.randomUUID(), phoneNumber, UserRole.MECHANIC));
        when(authenticationManager.authenticate(any(PhoneOtpAuthenticationToken.class)))
                .thenReturn(authentication);

        String view = controller.verifyOtp(
                "123456",
                request,
                new MockHttpServletResponse(),
                new ExtendedModelMap(),
                new RedirectAttributesModelMap());

        assertEquals("redirect:/dashboard", view);
        verify(sessionAuthenticationStrategy).onAuthentication(any(), any(), any());
        verify(securityContextRepository).saveContext(any(), any(), any());
    }
}
