package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.MechanicReferralSummary;
import in.eurogrip.connect.repository.ShopReferralRepository;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShopReferralService {

    private static final Pattern REFERRAL_CODE = Pattern.compile("[a-f0-9]{32}");

    private final ShopUserRepository users;
    private final ShopReferralRepository referrals;
    private final JdbcTemplate jdbcTemplate;
    private final RlsContextService rlsContext;

    public ShopReferralService(
            ShopUserRepository users,
            ShopReferralRepository referrals,
            JdbcTemplate jdbcTemplate,
            RlsContextService rlsContext) {
        this.users = users;
        this.referrals = referrals;
        this.jdbcTemplate = jdbcTemplate;
        this.rlsContext = rlsContext;
    }

    @Transactional(readOnly = true)
    public MechanicReferralSummary summaryForCurrentMechanic() {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        String referralCode = users.findById(principal.userId())
                .orElseThrow(() -> new IllegalStateException("The signed-in shop account is missing."))
                .getReferralCode();
        return new MechanicReferralSummary(referralCode, referrals.countByReferrer_Id(principal.userId()));
    }

    @Transactional
    public boolean recordVerifiedSignup(String referralCode) {
        rlsContext.setCurrentUserContext("MECHANIC");
        String normalizedCode = referralCode == null ? "" : referralCode.trim().toLowerCase(Locale.ROOT);
        if (!REFERRAL_CODE.matcher(normalizedCode).matches()) {
            return false;
        }
        Boolean recorded = jdbcTemplate.queryForObject(
                "select public.record_verified_shop_referral(?)",
                Boolean.class,
                normalizedCode);
        return Boolean.TRUE.equals(recorded);
    }
}
