package in.eurogrip.connect.entity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TyreOrderTest {

    @Test
    void advancesOnlyFromPendingToShippedToDelivered() {
        TyreOrder order = new TyreOrder(null, BigDecimal.TEN);

        order.advanceTo(TyreOrderStatus.SHIPPED);
        assertEquals(TyreOrderStatus.SHIPPED, order.getStatus());

        order.advanceTo(TyreOrderStatus.DELIVERED);
        assertEquals(TyreOrderStatus.DELIVERED, order.getStatus());
    }

    @Test
    void cannotSkipOrderShipmentState() {
        TyreOrder order = new TyreOrder(null, BigDecimal.TEN);

        assertThrows(IllegalStateException.class, () -> order.advanceTo(TyreOrderStatus.DELIVERED));
        assertEquals(TyreOrderStatus.PENDING, order.getStatus());
    }
}
