package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.ProgramEconomicsForm;
import in.eurogrip.connect.dto.ProgramEconomicsReport;
import in.eurogrip.connect.entity.ProgramEconomics;
import in.eurogrip.connect.repository.ProgramEconomicsRepository;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProgramEconomicsService {

    private static final int SETTINGS_ID = 1;

    private final ProgramEconomicsRepository repository;
    private final RlsContextService rlsContext;

    public ProgramEconomicsService(ProgramEconomicsRepository repository, RlsContextService rlsContext) {
        this.repository = repository;
        this.rlsContext = rlsContext;
    }

    @Transactional(readOnly = true)
    public ProgramEconomics currentSettingsForAdmin() {
        rlsContext.setCurrentUserContext("ADMIN");
        return repository.findById(SETTINGS_ID)
                .orElseThrow(() -> new IllegalStateException("Program economics settings are missing."));
    }

    @Transactional(readOnly = true)
    public ProgramEconomicsReport reportForAdmin() {
        return ProgramEconomicsReport.from(currentSettingsForAdmin());
    }

    @Transactional
    public ProgramEconomicsReport updateForAdmin(ProgramEconomicsForm form) {
        rlsContext.setCurrentUserContext("ADMIN");
        if (form == null
                || !isValidAmount(form.getBusinessUnitRevenue())
                || !isValidBudgetPercent(form.getBudgetPercent())
                || !isValidAmount(form.getSubscriptionDiscountSpend())
                || !isValidAmount(form.getRewardsSpend())
                || !isValidAmount(form.getHostingSpend())
                || !isValidAmount(form.getFieldActivationSpend())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check all revenue, budget, and spend values.");
        }
        ProgramEconomics settings = repository.findById(SETTINGS_ID)
                .orElseThrow(() -> new IllegalStateException("Program economics settings are missing."));
        settings.update(
                form.getBusinessUnitRevenue(),
                form.getBudgetPercent(),
                form.getSubscriptionDiscountSpend(),
                form.getRewardsSpend(),
                form.getHostingSpend(),
                form.getFieldActivationSpend());
        return ProgramEconomicsReport.from(repository.save(settings));
    }

    private static boolean isValidBudgetPercent(BigDecimal value) {
        return value != null
                && value.compareTo(new BigDecimal("1.50")) >= 0
                && value.compareTo(new BigDecimal("2.00")) <= 0
                && value.stripTrailingZeros().scale() <= 2;
    }

    private static boolean isValidAmount(BigDecimal value) {
        return value != null
                && value.signum() >= 0
                && value.precision() - value.scale() <= 12
                && value.stripTrailingZeros().scale() <= 2;
    }
}
