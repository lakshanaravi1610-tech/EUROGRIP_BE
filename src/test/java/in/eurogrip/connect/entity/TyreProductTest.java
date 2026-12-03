package in.eurogrip.connect.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TyreProductTest {

    @Test
    void reservesRequestedStock() {
        TyreProduct product = new TyreProduct("TYRE-1", "Road Star", "90/90-12", BigDecimal.TEN, 4);

        product.reserveStock(3);

        assertEquals(1, product.getStockQuantity());
    }

    @Test
    void rejectsReservationThatWouldOversell() {
        TyreProduct product = new TyreProduct("TYRE-1", "Road Star", "90/90-12", BigDecimal.TEN, 2);

        assertThrows(IllegalStateException.class, () -> product.reserveStock(3));
        assertEquals(2, product.getStockQuantity());
    }
}
