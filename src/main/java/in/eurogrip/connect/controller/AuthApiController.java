package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.ApiError;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.security.PasswordAuthenticationProvider;
import in.eurogrip.connect.security.PhoneNumberNormalizer;
import in.eurogrip.connect.security.ShopPrincipal;
import in.eurogrip.connect.security.TooManyAttemptsException;
import in.eurogrip.connect.service.AccountService;
import in.eurogrip.connect.service.ShopReferralService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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

/** JSON sign-up and sign-in endpoints for the frontend. */
@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private static final Pattern REFERRAL_CODE = Pattern.compile("[a-f0-9]{32}");
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthApiController.class);

    private final AccountService accounts;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final ShopReferralService referralService;

    public AuthApiController(
            AccountService accounts,
            AuthenticationManager authenticationManager,
            SecurityContextRepository securityContextRepository,
            SessionAuthenticationStrategy sessionAuthenticationStrategy,
            ShopReferralService referralService) {
        this.accounts = accounts;
        this.authenticationManager = authenticationManager;
        this.securityContextRepository = securityContextRepository;
        this.sessionAuthenticationStrategy = sessionAuthenticationStrategy;
        this.referralService = referralService;
    }

    public record SignUpRequest(String phoneNumber, String password, String referralCode) {
    }

    public record SignInRequest(String phoneNumber, String password) {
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

    /** Creates a shop account and signs it in. */
    @PostMapping("/sign-up")
    public ResponseEntity<?> signUp(
            @RequestBody SignUpRequest body, HttpServletRequest request, HttpServletResponse response) {
        String referralCode = null;
        if (body.referralCode() != null && !body.referralCode().isBlank()) {
            referralCode = body.referralCode().trim().toLowerCase(Locale.ROOT);
            if (!REFERRAL_CODE.matcher(referralCode).matches()) {
                return error(HttpStatus.BAD_REQUEST, "This invitation link is not valid.", "referral.invalid");
            }
        }
        ShopUser user;
        try {
            user = accounts.register(PhoneNumberNormalizer.normalizeIndianMobile(body.phoneNumber()), body.password());
        } catch (AccountService.InvalidPasswordException exception) {
            return error(HttpStatus.BAD_REQUEST, exception.getMessage(), exception.code());
        } catch (IllegalArgumentException exception) {
            return error(HttpStatus.BAD_REQUEST, exception.getMessage(), "auth.phoneInvalid");
        } catch (AccountService.PhoneTakenException | DataIntegrityViolationException exception) {
            // The second case is two sign-ups for one number arriving together.
            return error(HttpStatus.CONFLICT, "This mobile number already has an account.", "auth.phoneTaken");
        }
        Authentication authentication = PasswordAuthenticationProvider.signedIn(user, true);
        ShopPrincipal principal = startSession(authentication, request, response);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(CurrentUser.from(principal, creditReferral(principal, referralCode)));
    }

    @PostMapping("/sign-in")
    public ResponseEntity<?> signIn(
            @RequestBody SignInRequest body, HttpServletRequest request, HttpServletResponse response) {
        String phone;
        try {
            phone = PhoneNumberNormalizer.normalizeIndianMobile(body.phoneNumber());
        } catch (IllegalArgumentException exception) {
            return error(HttpStatus.BAD_REQUEST, exception.getMessage(), "auth.phoneInvalid");
        }
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(phone, body.password()));
        } catch (TooManyAttemptsException exception) {
            return error(HttpStatus.TOO_MANY_REQUESTS, exception.getMessage(), "auth.tooManyAttempts");
        } catch (AuthenticationException exception) {
            return error(HttpStatus.UNAUTHORIZED, "The mobile number or password is not correct.",
                    "auth.badCredentials");
        }
        return ResponseEntity.ok(CurrentUser.from(startSession(authentication, request, response), null));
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

    private ShopPrincipal startSession(
            Authentication authentication, HttpServletRequest request, HttpServletResponse response) {
        sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
        return (ShopPrincipal) authentication.getPrincipal();
    }

    /** A referral that cannot be stored must not undo a successful sign-up. */
    private String creditReferral(ShopPrincipal principal, String referralCode) {
        if (referralCode == null) {
            return null;
        }
        try {
            return referralService.recordVerifiedSignup(referralCode) ? "credited" : "notRecorded";
        } catch (DataAccessException exception) {
            LOGGER.error("Could not record a referral after a sign-up.", exception);
            return "error";
        }
    }

    private static ResponseEntity<ApiError> error(HttpStatus status, String message, String... codes) {
        return ResponseEntity.status(status).body(new ApiError(message, List.of(codes)));
    }
}
