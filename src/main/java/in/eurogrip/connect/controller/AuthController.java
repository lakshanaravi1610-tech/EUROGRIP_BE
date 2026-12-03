package in.eurogrip.connect.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.security.LoginRoleMismatchException;
import in.eurogrip.connect.security.OtpAuthenticationException;
import in.eurogrip.connect.security.PhoneNumberNormalizer;
import in.eurogrip.connect.security.PhoneOtpAuthenticationToken;
import in.eurogrip.connect.security.ShopPrincipal;
import in.eurogrip.connect.service.PhoneOtpService;
import in.eurogrip.connect.service.ShopReferralService;
import java.util.Locale;
import java.util.regex.Pattern;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.session.SessionAuthenticationStrategy;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private static final String PENDING_PHONE = "pendingOtpPhone";
    private static final String PENDING_REFERRAL = "pendingReferralCode";
    private static final String PENDING_ROLE = "pendingLoginRole";
    private static final Pattern SIX_DIGIT_CODE = Pattern.compile("\\d{6}");
    private static final Pattern REFERRAL_CODE = Pattern.compile("[a-f0-9]{32}");
    private static final Logger LOGGER = LoggerFactory.getLogger(AuthController.class);

    private final PhoneOtpService phoneOtpService;
    private final AuthenticationManager authenticationManager;
    private final SecurityContextRepository securityContextRepository;
    private final SessionAuthenticationStrategy sessionAuthenticationStrategy;
    private final ShopReferralService referralService;

    public AuthController(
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

    @GetMapping("/login")
    public String login(
            Authentication authentication,
            @RequestParam(name = "ref", required = false) String referralCode,
            Model model) {
        if (authentication != null && !(authentication instanceof AnonymousAuthenticationToken)) {
            return "redirect:/dashboard";
        }
        String normalizedReferralCode = normalizeReferralCode(referralCode);
        model.addAttribute("referralCode", normalizedReferralCode);
        if (hasValue(referralCode) && normalizedReferralCode == null) {
            model.addAttribute("referralInvalid", true);
        }
        return "login";
    }

    @PostMapping("/auth/request-otp")
    public String requestOtp(
            @RequestParam String phoneNumber,
            @RequestParam(name = "loginRole", required = false) String loginRoleValue,
            @RequestParam(required = false) String referralCode,
            HttpServletRequest request,
            Model model) {
        UserRole requestedRole = parseLoginRole(loginRoleValue);
        if (requestedRole == null) {
            model.addAttribute("loginRoleError", true);
            model.addAttribute("phoneNumber", phoneNumber);
            return "login";
        }
        String normalizedReferralCode = normalizeReferralCode(referralCode);
        model.addAttribute("referralCode", normalizedReferralCode);
        if (hasValue(referralCode) && normalizedReferralCode == null) {
            model.addAttribute("referralInvalid", true);
            model.addAttribute("phoneNumber", phoneNumber);
            return "login";
        }
        String normalizedPhone;
        try {
            normalizedPhone = PhoneNumberNormalizer.normalizeIndianMobile(phoneNumber);
            phoneOtpService.requestCode(normalizedPhone);
        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("phoneNumber", phoneNumber);
            return "login";
        } catch (OtpAuthenticationException exception) {
            model.addAttribute("error", exception.getMessage());
            model.addAttribute("phoneNumber", phoneNumber);
            return "login";
        }
        HttpSession session = request.getSession(true);
        session.setAttribute(PENDING_PHONE, normalizedPhone);
        session.setAttribute(PENDING_ROLE, requestedRole);
        if (normalizedReferralCode == null) {
            session.removeAttribute(PENDING_REFERRAL);
        } else {
            session.setAttribute(PENDING_REFERRAL, normalizedReferralCode);
        }
        model.addAttribute("phoneNumber", normalizedPhone);
        model.addAttribute("loginRole", requestedRole.name());
        return "verify-otp";
    }

    @PostMapping("/auth/verify-otp")
    public String verifyOtp(
            @RequestParam String code,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model,
            RedirectAttributes redirectAttributes) {
        HttpSession session = request.getSession(false);
        String phoneNumber = session == null ? null : (String) session.getAttribute(PENDING_PHONE);
        String referralCode = session == null ? null : (String) session.getAttribute(PENDING_REFERRAL);
        UserRole requestedRole = session == null ? null : (UserRole) session.getAttribute(PENDING_ROLE);
        if (phoneNumber == null || requestedRole == null) {
            if (session != null) {
                clearPendingLogin(session);
            }
            model.addAttribute("error", "Your sign-in session expired. Please request a new code.");
            return "login";
        }
        if (!SIX_DIGIT_CODE.matcher(code).matches()) {
            model.addAttribute("phoneNumber", phoneNumber);
            model.addAttribute("referralCode", referralCode);
            model.addAttribute("loginRole", requestedRole.name());
            model.addAttribute("error", "Enter the 6-digit code.");
            return "verify-otp";
        }
        try {
            Authentication authentication = authenticationManager.authenticate(
                    new PhoneOtpAuthenticationToken(phoneNumber, code, requestedRole));
            ShopPrincipal principal = (ShopPrincipal) authentication.getPrincipal();
            if (principal.role() != requestedRole) {
                clearPendingLogin(session);
                model.addAttribute("phoneNumber", phoneNumber);
                model.addAttribute("referralCode", referralCode);
                model.addAttribute("loginRoleError", true);
                return "login";
            }
            clearPendingLogin(session);
            sessionAuthenticationStrategy.onAuthentication(authentication, request, response);
            SecurityContext context = SecurityContextHolder.createEmptyContext();
            context.setAuthentication(authentication);
            SecurityContextHolder.setContext(context);
            securityContextRepository.saveContext(context, request, response);
            if (principal.newlyRegistered()
                    && principal.role() == UserRole.MECHANIC
                    && referralCode != null) {
                try {
                    boolean recorded = referralService.recordVerifiedSignup(referralCode);
                    redirectAttributes.addFlashAttribute(
                            "referralResult", recorded ? "credited" : "notRecorded");
                } catch (DataAccessException exception) {
                    LOGGER.error("Could not record a referral after a verified sign-up.", exception);
                    redirectAttributes.addFlashAttribute("referralResult", "error");
                }
            }
            return "redirect:/dashboard";
        } catch (LoginRoleMismatchException exception) {
            clearPendingLogin(session);
            model.addAttribute("phoneNumber", phoneNumber);
            model.addAttribute("referralCode", referralCode);
            model.addAttribute("loginRoleError", true);
            return "login";
        } catch (AuthenticationException exception) {
            model.addAttribute("phoneNumber", phoneNumber);
            model.addAttribute("referralCode", referralCode);
            model.addAttribute("loginRole", requestedRole.name());
            model.addAttribute("error", exception.getMessage());
            return "verify-otp";
        }
    }

    private static UserRole parseLoginRole(String value) {
        if (UserRole.ADMIN.name().equals(value)) {
            return UserRole.ADMIN;
        }
        if (UserRole.MECHANIC.name().equals(value)) {
            return UserRole.MECHANIC;
        }
        return null;
    }

    private static void clearPendingLogin(HttpSession session) {
        session.removeAttribute(PENDING_PHONE);
        session.removeAttribute(PENDING_REFERRAL);
        session.removeAttribute(PENDING_ROLE);
    }

    private static String normalizeReferralCode(String value) {
        if (!hasValue(value)) {
            return null;
        }
        String normalized = value.trim().toLowerCase(Locale.ROOT);
        return REFERRAL_CODE.matcher(normalized).matches() ? normalized : null;
    }

    private static boolean hasValue(String value) {
        return value != null && !value.isBlank();
    }
}
