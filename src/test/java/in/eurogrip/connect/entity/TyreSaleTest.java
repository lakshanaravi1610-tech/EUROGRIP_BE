package in.eurogrip.connect.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class TyreSaleTest {

    @Test
    void calculatesProfitAndRewardPointsFromServerSideCost() {
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        TyreProduct product = new TyreProduct(
                "TYRE-1", "Road Star", "90/90-12", new BigDecimal("100.00"), 10);

        TyreSale sale = new TyreSale(owner, product, 2, new BigDecimal("125.00"), LocalDate.now(), 20);

        assertEquals(new BigDecimal("50.00"), sale.getProfit());
        assertEquals(20, sale.getPointsAwarded());
        assertEquals(new BigDecimal("100.00"), sale.getUnitCost());
    }

    @Test
    void recordsLossesWithoutPretendingThereWasProfit() {
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        TyreProduct product = new TyreProduct(
                "TYRE-1", "Road Star", "90/90-12", new BigDecimal("100.00"), 10);

        TyreSale sale = new TyreSale(owner, product, 1, new BigDecimal("90.00"), LocalDate.now(), 10);

        assertEquals(new BigDecimal("-10.00"), sale.getProfit());
    }
}
