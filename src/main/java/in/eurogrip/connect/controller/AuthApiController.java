package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.ApiError;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.security.LoginRoleMismatchException;
import in.eurogrip.connect.security.OtpAuthenticationException;
import in.eurogrip.connect.security.PhoneNumberNormalizer;
import in.eurogrip.connect.security.PhoneOtpAuthenticationToken;
import in.eurogrip.connect.security.ShopPrincipal;
import in.eurogrip.connect.service.PhoneOtpService;
import in.eurogrip.connect.service.ShopReferralService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** JSON sign-in endpoints for the frontend. */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private static final String PENDING_PHONE = "apiPendingPhone";
    private static final String PENDING_ROLE = "apiPendingRole";
    private static final String PENDING_REFERRAL = "apiPendingReferralCode";
    private static final Pattern SIX_DIGIT_CODE = Pattern.compile("\\d{6}");
    private static final Pattern REFERRAL_CODE = Pattern.compile("[a-f0-9]{32}");
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthApiController.class);

    private final PhoneOtpService phoneOtpService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final ShopReferralService referralService;

    public AuthApiController(
            PhoneOtpService phoneOtpService,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            SessionAuthenticationStrategy sessionAuthenticationStrategy,
            ShopReferralService referralService) {
        this.phoneOtpService = phoneOtpService;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
        this.referralService = referralService;
    }

    public record OtpRequest(String phoneNumber, UserRole role, String referralCode) {
    }

    public record OtpVerification(String code) {
    }

    /** {@code referralResult} is only set by a sign-up that used an invitation link. */
    public record CurrentUser(UUID id, String phoneNumber, UserRole role, String referralResult) {
        static CurrentUser from(ShopPrincipal principal, String referralResult) {
            return new CurrentUser(principal.userId(), principal.phoneNumber(), principal.role(), referralResult);
        }
    }

    @GetMapping("/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of("headerName", token.getHeaderName(), "token", token.getToken());
    }

    @PostMapping("/request-otp")
    public ResponseEntity<?> requestOtp(@RequestBody OtpRequest body, HttpServletRequest request) {
        if (body.role() == null) {
            return error(HttpStatus.BAD_REQUEST, "Choose a sign-in option.", "auth.chooseRole");
        }
        String referralCode = null;
        if (body.referralCode() != null && !body.referralCode().isBlank()) {
            referralCode = body.referralCode().trim().toLowerCase(Locale.ROOT);
            if (!REFERRAL_CODE.matcher(referralCode).matches()) {
                return error(HttpStatus.BAD_REQUEST, "This invitation link is not valid.", "referral.invalid");
            }
        }
        String phone;
        try {
            phone = PhoneNumberNormalizer.normalizeIndianMobile(body.phoneNumber());
            phoneOtpService.requestCode(phone);
        } catch (IllegalArgumentException | OtpAuthenticationException exception) {
            return error(HttpStatus.BAD_REQUEST, exception.getMessage());
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(PENDING_PHONE, phone);
        session.setAttribute(PENDING_ROLE, body.role());
        if (referralCode == null) {
            session.removeAttribute(PENDING_REFERRAL);
        } else {
            session.setAttribute(PENDING_REFERRAL, referralCode);
        }
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(
            @RequestBody OtpVerification body, HttpServletRequest request, HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        String phone = session == null ? null : (String) session.getAttribute(PENDING_PHONE);
        UserRole role = session == null ? null : (UserRole) session.getAttribute(PENDING_ROLE);
        if (phone == null || role == null) {
            return error(HttpStatus.BAD_REQUEST, "Your sign-in session expired. Request a new code.");
        }
        if (body.code() == null || !SIX_DIGIT_CODE.matcher(body.code()).matches()) {
            return error(HttpStatus.BAD_REQUEST, "Enter the 6-digit code.");
        }
        String referralCode = (String) session.getAttribute(PENDING_REFERRAL);
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    new PhoneOtpAuthenticationToken(phone, body.code(), role));
        } catch (LoginRoleMismatchException exception) {
            return roleMismatch(session);
        } catch (AuthenticationException exception) {
            return error(HttpStatus.UNAUTHORIZED, exception.getMessage());
        }
        ShopPrincipal principal = (ShopPrincipal) authentication.getPrincipal();
        if (principal.role() != role) {
            return roleMismatch(session);
        }
        clearPendingLogin(session);
        sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        return ResponseEntity.ok(CurrentUser.from(principal, creditReferral(principal, referralCode)));
    }

    @GetMapping("/me")
    public CurrentUser me(@AuthenticationPrincipal ShopPrincipal principal) {
        return CurrentUser.from(principal, null);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        new SecurityContextLogoutHandler().logout(request, response, authentication);
        return ResponseEntity.noContent().build();
    }

    /** A referral that cannot be stored must not undo a successful sign-in. */
    private String creditReferral(ShopPrincipal principal, String referralCode) {
        if (!principal.newlyRegistered() || principal.role() != UserRole.MECHANIC || referralCode == null) {
            return null;
        }
        try {
            return referralService.recordVerifiedSignup(referralCode) ? "credited" : "notRecorded";
        } catch (DataAccessException exception) {
            LOGGER.error("Could not record a referral after a verified sign-up.", exception);
            return "error";
        }
    }

    private static ResponseEntity<ApiError> roleMismatch(HttpSession session) {
        clearPendingLogin(session);
        return error(HttpStatus.UNAUTHORIZED, new LoginRoleMismatchException().getMessage(), "auth.roleMismatch");
    }

    private static void clearPendingLogin(HttpSession session) {
        session.removeAttribute(PENDING_PHONE);
        session.removeAttribute(PENDING_ROLE);
        session.removeAttribute(PENDING_REFERRAL);
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String message, String... codes) {
        return ResponseEntity.status(status).body(new ApiError(message, List.of(codes)));
    }
}
