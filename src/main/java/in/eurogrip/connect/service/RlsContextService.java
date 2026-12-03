package in.eurogrip.connect.service;

import in.eurogrip.connect.security.ShopPrincipal;
import java.util.Arrays;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class RlsContextService {

    private final JdbcTemplate jdbcTemplate;

    public RlsContextService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public ShopPrincipal setCurrentUserContext(String... allowedRoles) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String role = authentication == null || !authentication.isAuthenticated()
                ? null
                : authentication.getAuthorities().stream()
                        .map(authority -> authority.getAuthority().replaceFirst("^ROLE_", ""))
                        .filter(authority -> Arrays.asList(allowedRoles).contains(authority))
                        .findFirst()
                        .orElse(null);
        if (role == null || !(authentication.getPrincipal() instanceof ShopPrincipal principal)
                || !principal.role().name().equals(role)) {
            throw new AccessDeniedException("The current account cannot access this data.");
        }
        jdbcTemplate.queryForObject(
                "select set_config('app.user_id', ?, true)", String.class, principal.userId().toString());
        jdbcTemplate.queryForObject(
                "select set_config('app.user_role', ?, true)", String.class, role);
        return principal;
    }
}
