package in.eurogrip.connect.service;

import in.eurogrip.connect.config.SupabaseAuthProperties;
import in.eurogrip.connect.dto.VerifiedPhoneAccount;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.security.LoginRoleMismatchException;
import in.eurogrip.connect.security.OtpAuthenticationException;
import com.fasterxml.jackson.databind.JsonNode;
import jakarta.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

@Service
public class SupabasePhoneOtpService implements PhoneOtpService {

    private static final Logger LOGGER = LoggerFactory.getLogger(SupabasePhoneOtpService.class);
    private static final String DEVELOPMENT_CODE = "123456";

    private final SupabaseAuthProperties properties;
    private final ShopUserRepository users;
    private final RestClient restClient;
    private final Set<String> adminPhones;

    public SupabasePhoneOtpService(
            SupabaseAuthProperties properties,
            ShopUserRepository users,
            @Value("${app.auth.admin-phones:}") String configuredAdminPhones) {
        this.properties = properties;
        this.users = users;
        this.restClient = RestClient.create();
        this.adminPhones = Arrays.stream(configuredAdminPhones.split(","))
                .map(String::trim)
                .filter(phone -> !phone.isEmpty())
                .map(SupabasePhoneOtpService::normalizeConfiguredPhone)
                .collect(Collectors.toUnmodifiableSet());
    }

    @PostConstruct
    public void validateConfiguration() {
        if (properties.isPartiallyConfigured()) {
            throw new IllegalStateException(
                    "Configure both SUPABASE_URL and SUPABASE_ANON_KEY, or leave both unset for development.");
        }
    }

    @Override
    public void requestCode(String phoneNumber) {
        if (!properties.isConfigured()) {
            return;
        }
        try {
            restClient.post()
                    .uri(properties.getUrl() + "/auth/v1/otp")
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .header("apikey", properties.getAnonKey())
                    .body(Map.of("phone", phoneNumber, "create_user", true))
                    .retrieve()
                    .toBodilessEntity();
        } catch (RestClientResponseException exception) {
            LOGGER.warn("Supabase OTP request failed with HTTP status {}", exception.getStatusCode());
            throw new OtpAuthenticationException("We could not send a code. Check the number and try again.");
        } catch (ResourceAccessException exception) {
            LOGGER.warn("Supabase OTP request could not reach the auth service.");
            throw new OtpAuthenticationException("We could not reach the sign-in service. Please try again.");
        }
    }

    @Override
    public VerifiedPhoneAccount verifyCode(String phoneNumber, String code, UserRole requestedRole) {
        if (!properties.isConfigured()) {
            if (!DEVELOPMENT_CODE.equals(code)) {
                throw new OtpAuthenticationException("That code is not correct. Try 123456 in development mode.");
            }
        } else {
            verifyWithSupabase(phoneNumber, code);
        }

        ShopUser existing = users.findByPhoneNumber(phoneNumber).orElse(null);
        UserRole actualRole = adminPhones.contains(phoneNumber)
                ? UserRole.ADMIN
                : existing == null ? UserRole.MECHANIC : existing.getRole();
        if (requestedRole != actualRole) {
            throw new LoginRoleMismatchException();
        }
        boolean newlyRegistered = existing == null;
        ShopUser user = existing;
        if (user == null) {
            UserRole role = adminPhones.contains(phoneNumber) ? UserRole.ADMIN : UserRole.MECHANIC;
            user = users.save(new ShopUser(phoneNumber, role));
        }
        if (adminPhones.contains(phoneNumber) && user.getRole() != UserRole.ADMIN) {
            user.setRole(UserRole.ADMIN);
            user = users.save(user);
        }
        return new VerifiedPhoneAccount(user, newlyRegistered);
    }

    private void verifyWithSupabase(String phoneNumber, String code) {
        try {
            JsonNode response = restClient.post()
                    .uri(properties.getUrl() + "/auth/v1/verify")
                    .header(HttpHeaders.CONTENT_TYPE, "application/json")
                    .header("apikey", properties.getAnonKey())
                    .body(Map.of("phone", phoneNumber, "token", code, "type", "sms"))
                    .retrieve().body(JsonNode.class);
            if (response == null || !phoneNumber.equals(response.path("user").path("phone").asText())) {
                throw new OtpAuthenticationException("We could not verify that code. Request a new one.");
            }
        } catch (RestClientResponseException exception) {
            LOGGER.info("Supabase OTP verification failed with HTTP status {}", exception.getStatusCode());
            throw new OtpAuthenticationException("That code is invalid or expired. Request a new one.");
        } catch (ResourceAccessException exception) {
            LOGGER.warn("Supabase OTP verification could not reach the auth service.");
            throw new OtpAuthenticationException("We could not reach the sign-in service. Please try again.");
        }
    }

    private static String normalizeConfiguredPhone(String phone) {
        try {
            return in.eurogrip.connect.security.PhoneNumberNormalizer.normalizeIndianMobile(phone);
        } catch (IllegalArgumentException exception) {
            throw new IllegalStateException("EUROGRIP_ADMIN_PHONES contains an invalid Indian mobile number.");
        }
    }
}
