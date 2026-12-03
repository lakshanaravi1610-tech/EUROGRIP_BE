package in.eurogrip.connect.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import in.eurogrip.connect.entity.ProgramEconomics;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ProgramEconomicsReportTest {

    @Test
    void calculatesBudgetEqualAllocationsActualSpendAndRemainingAmount() {
        ProgramEconomics settings = new ProgramEconomics(
                new BigDecimal("100000.00"),
                new BigDecimal("1.50"),
                new BigDecimal("200.00"),
                new BigDecimal("300.00"),
                new BigDecimal("100.00"),
                new BigDecimal("50.00"));

        ProgramEconomicsReport report = ProgramEconomicsReport.from(settings);

        assertEquals(new BigDecimal("1500.00"), report.totalBudget());
        assertEquals(new BigDecimal("650.00"), report.totalSpent());
        assertEquals(new BigDecimal("850.00"), report.remainingBudget());
        assertEquals(new BigDecimal("43.33"), report.utilizationPercent());
        assertEquals(
                new BigDecimal("1500.00"),
                report.allocations().stream()
                        .map(BudgetAllocation::plannedAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    @Test
    void reportsUndefinedUtilizationWhenRevenueProducesNoBudget() {
        ProgramEconomics settings = new ProgramEconomics(
                BigDecimal.ZERO,
                new BigDecimal("1.50"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO);

        assertNull(ProgramEconomicsReport.from(settings).utilizationPercent());
    }

    @Test
    void assignsRoundingRemainderAndShowsOverspend() {
        ProgramEconomics settings = new ProgramEconomics(
                new BigDecimal("10.00"),
                new BigDecimal("1.50"),
                new BigDecimal("0.20"),
                BigDecimal.ZERO,
                BigDecimal.ZERO,
                BigDecimal.ZERO);

        ProgramEconomicsReport report = ProgramEconomicsReport.from(settings);

        assertEquals(new BigDecimal("0.15"), report.totalBudget());
        assertEquals(new BigDecimal("0.06"), report.allocations().get(3).plannedAmount());
        assertEquals(new BigDecimal("-0.05"), report.remainingBudget());
        assertEquals(new BigDecimal("133.33"), report.utilizationPercent());
    }
}
