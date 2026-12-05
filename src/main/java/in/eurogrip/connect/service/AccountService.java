package in.eurogrip.connect.service;

import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.security.PhoneNumberNormalizer;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Accounts signed in to with a mobile number and password. Anyone may create a shop account. Admin
 * accounts cannot be created that way: their numbers and password come from the server configuration,
 * because phone numbers are not verified.
 */
@Service
public class AccountService {

    public static final int MINIMUM_PASSWORD_LENGTH = 8;
    /* BCrypt ignores everything after 72 bytes. */
    private static final int MAXIMUM_PASSWORD_BYTES = 72;
    private static final Logger LOGGER = LoggerFactory.getLogger(AccountService.class);

    private final ShopUserRepository users;
    private final PasswordEncoder encoder;
    private final Set<String> adminPhones;
    private final String adminPasswordHash;

    public AccountService(
            ShopUserRepository users,
            PasswordEncoder encoder,
            @Value("${app.auth.admin-phones:}") String configuredAdminPhones,
            @Value("${app.auth.admin-password:}") String adminPassword) {
        this.users = users;
        this.encoder = encoder;
        this.adminPhones = Arrays.stream(configuredAdminPhones.split(","))
                .map(String::trim)
                .filter(phone -> !phone.isEmpty())
                .map(AccountService::normalizeConfiguredPhone)
                .collect(Collectors.toUnmodifiableSet());
        if (adminPassword.isBlank()) {
            this.adminPasswordHash = null;
            if (!adminPhones.isEmpty()) {
                LOGGER.warn("Admin sign-in is off until EUROGRIP_ADMIN_PASSWORD is set.");
            }
        } else if (passwordProblem(adminPassword) != null) {
            throw new IllegalStateException("EUROGRIP_ADMIN_PASSWORD must be 8 to 72 characters long.");
        } else {
            this.adminPasswordHash = encoder.encode(adminPassword);
        }
    }

    /** {@code phone} must already be normalized. */
    @Transactional
    public ShopUser register(String phone, String password) {
        String problem = passwordProblem(password);
        if (problem != null) {
            throw new InvalidPasswordException(problem);
        }
        // An admin number is reported as taken, so that sign-up does not reveal which numbers those are.
        if (adminPhones.contains(phone) || users.findByPhoneNumber(phone).isPresent()) {
            throw new PhoneTakenException();
        }
        ShopUser user = new ShopUser(phone, UserRole.MECHANIC);
        user.setPasswordHash(encoder.encode(password));
        return users.saveAndFlush(user);
    }

    /** Empty when the number and password do not belong together. */
    @Transactional
    public Optional<ShopUser> signIn(String phone, String password) {
        if (password == null || password.getBytes(StandardCharsets.UTF_8).length > MAXIMUM_PASSWORD_BYTES) {
            return Optional.empty();
        }
        if (adminPhones.contains(phone)) {
            if (adminPasswordHash == null || !encoder.matches(password, adminPasswordHash)) {
                return Optional.empty();
            }
            ShopUser admin = users.findByPhoneNumber(phone).orElseGet(() -> new ShopUser(phone, UserRole.ADMIN));
            admin.setRole(UserRole.ADMIN);
            return Optional.of(users.save(admin));
        }
        // A number that is no longer configured as admin cannot sign in to its old admin account.
        return users.findByPhoneNumber(phone)
                .filter(user -> user.getRole() == UserRole.MECHANIC)
                .filter(user -> user.getPasswordHash() != null && encoder.matches(password, user.getPasswordHash()));
    }

    /** The translation key describing what is wrong with a new password, or null. */
    private static String passwordProblem(String password) {
        if (password == null || password.isBlank() || password.length() < MINIMUM_PASSWORD_LENGTH) {
            return "auth.passwordTooShort";
        }
        return password.getBytes(StandardCharsets.UTF_8).length > MAXIMUM_PASSWORD_BYTES
                ? "auth.passwordTooLong"
                : null;
    }

    private static String normalizeConfiguredPhone(String phone) {
        try {
            return PhoneNumberNormalizer.normalizeIndianMobile(phone);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("EUROGRIP_ADMIN_PHONES contains an invalid Indian mobile number.");
        }
    }

    public static class PhoneTakenException extends RuntimeException {
    }

    public static class InvalidPasswordException extends RuntimeException {
        private final String code;

        public InvalidPasswordException(String code) {
            super("Choose a password of 8 to 72 characters.");
            this.code = code;
        }

        public String code() {
            return code;
        }
    }
}
