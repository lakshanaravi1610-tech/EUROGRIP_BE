package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.CustomerSummary;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.entity.TyreSale;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.TyreSaleRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    private static final LocalDate TODAY = LocalDate.now();

    @Mock
    private TyreSaleRepository sales;

    @Mock
    private RlsContextService rlsContext;

    @InjectMocks
    private CustomerService service;

    @Test
    void groupsSalesByMobileAndTiesVehicleOnlySalesToIt() {
        List<CustomerSummary> customers = customersFrom(
                sale(TODAY, 2, "Ravi", "+919876543210", "TN09AB1234"),
                sale(TODAY, 1, null, "+919876543210", null),
                sale(TODAY.minusDays(40), 1, "R. Kumar", null, "TN09AB1234"),
                sale(TODAY.minusDays(50), 4, null, null, "KA01CD5678"));

        assertEquals(2, customers.size());
        CustomerSummary ravi = customers.get(0);
        assertEquals("Ravi", ravi.name());
        assertEquals(List.of("TN09AB1234"), ravi.vehicleNumbers());
        assertEquals(2, ravi.visits());
        assertEquals(4, ravi.tyres());
        assertEquals(3, ravi.purchases().size());
        assertEquals(4, customers.get(1).tyres());
    }

    @Test
    void suggestsACheckTwelveMonthsAfterTheLastPurchase() {
        List<CustomerSummary> customers = customersFrom(
                sale(TODAY.minusMonths(11), 1, null, "+919876543210", null),
                sale(TODAY.minusMonths(12), 1, null, "+919123456789", null),
                sale(TODAY.minusMonths(30), 1, null, "+919876543210", null));

        assertFalse(customers.get(0).checkDue());
        assertTrue(customers.get(1).checkDue());
    }

    private List<CustomerSummary> customersFrom(TyreSale... newestFirst) {
        UUID userId = UUID.randomUUID();
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(userId, "+919000000000", UserRole.MECHANIC));
        when(sales.findIdentifiedCustomerSales(userId)).thenReturn(List.of(newestFirst));
        return service.customersForCurrentShop();
    }

    private static TyreSale sale(LocalDate soldAt, int quantity, String name, String phone, String vehicle) {
        TyreSale sale = new TyreSale(
                new ShopUser("+919000000000", UserRole.MECHANIC),
                new TyreProduct("TYRE-1", "Road Star", "90/90-12", new BigDecimal("100.00"), 10),
                quantity, new BigDecimal("125.00"), soldAt, 0);
        sale.setCustomer(name, phone, vehicle);
        return sale;
    }
}
