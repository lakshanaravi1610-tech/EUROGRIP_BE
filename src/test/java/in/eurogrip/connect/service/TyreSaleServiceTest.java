package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.CreateSaleRequest;
import in.eurogrip.connect.dto.TyreSaleResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.TyreOrderStatus;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.entity.TyreSale;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.TyreOrderRepository;
import in.eurogrip.connect.repository.TyreProductRepository;
import in.eurogrip.connect.repository.TyreSaleRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class TyreSaleServiceTest {

    @Mock
    private TyreSaleRepository sales;

    @Mock
    private TyreOrderRepository orders;

    @Mock
    private TyreProductRepository products;

    @Mock
    private ShopUserRepository users;

    @Mock
    private RlsContextService rlsContext;

    @InjectMocks
    private TyreSaleService service;

    @Test
    void recordsProfitAgainstCatalogueCostAndAwardsTenPointsPerDeliveredTyre() {
        TyreSaleResponse response = recordTwoTyres(2L, null);

        assertEquals(new BigDecimal("50.00"), response.profit());
        assertEquals(20, response.pointsAwarded());
    }

    // delivered tyres of this model, points already earned on it, points for a new sale of two
    @ParameterizedTest
    @CsvSource({
        ",    ,   0",
        "0,   ,   0",
        "1,   ,   10",
        "50,  ,   20",
        "5,   40, 10",
        "5,   50, 0",
        "2,   90, 0"
    })
    void onlyDeliveredTyresThatHaveNotEarnedPointsYetEarnThem(Long delivered, Long earned, int expected) {
        TyreSaleResponse response = recordTwoTyres(delivered, earned);

        assertEquals(2, response.quantity());
        assertEquals(new BigDecimal("50.00"), response.profit());
        assertEquals(expected, response.pointsAwarded());
    }

    @Test
    void locksTheShopBeforeCountingUnclaimedTyres() {
        recordTwoTyres(2L, null);

        var order = inOrder(users, orders, sales);
        order.verify(users).findByIdForUpdate(any());
        order.verify(orders).sumUnitsByOwnerProductAndStatus(any(), any(), any());
        order.verify(sales).sumPointsByOwnerAndProduct(any(), any());
        order.verify(sales).save(any());
    }

    @Test
    void tidiesTheCustomerDetailsOnASale() {
        TyreSaleResponse response = recordTwoTyres(2L, null, "  Ravi   Kumar ", "98765 43210", "tn 09-ab 1234");

        assertEquals("Ravi Kumar", response.customerName());
        assertEquals("+919876543210", response.customerPhone());
        assertEquals("TN09AB1234", response.vehicleNumber());
    }

    @ParameterizedTest
    @CsvSource({
        "12345,      ,           sales.customerPhoneInvalid",
        ",           AB,         sales.vehicleInvalid",
        ",           TN09/AB123, sales.vehicleInvalid"
    })
    void refusesCustomerDetailsThatCannotBeRight(String phone, String vehicle, String message) {
        CreateSaleRequest request = new CreateSaleRequest();
        request.setProductId(UUID.randomUUID());
        request.setQuantity(1);
        request.setSellingPrice(new BigDecimal("125.00"));
        request.setSoldAt(LocalDate.now());
        request.setCustomerPhone(phone);
        request.setVehicleNumber(vehicle);

        var failure = assertThrows(ResponseStatusException.class, () -> service.recordSale(request));

        assertEquals(message, failure.getReason());
        verify(sales, never()).save(any());
    }

    private TyreSaleResponse recordTwoTyres(Long delivered, Long earned) {
        return recordTwoTyres(delivered, earned, null, null, " ");
    }

    private TyreSaleResponse recordTwoTyres(
            Long delivered, Long earned, String customerName, String customerPhone, String vehicle) {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        TyreProduct product = new TyreProduct(
                "TYRE-1", "Road Star", "90/90-12", new BigDecimal("100.00"), 10);
        CreateSaleRequest request = new CreateSaleRequest();
        request.setProductId(productId);
        request.setQuantity(2);
        request.setSellingPrice(new BigDecimal("125.00"));
        request.setSoldAt(LocalDate.now());
        request.setCustomerName(customerName);
        request.setCustomerPhone(customerPhone);
        request.setVehicleNumber(vehicle);

        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(users.findByIdForUpdate(userId)).thenReturn(Optional.of(owner));
        when(orders.sumUnitsByOwnerProductAndStatus(userId, productId, TyreOrderStatus.DELIVERED))
                .thenReturn(delivered);
        when(sales.sumPointsByOwnerAndProduct(userId, productId)).thenReturn(earned);
        when(sales.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        return service.recordSale(request);
    }

    @Test
    void returnsExistingSaleWhenAnOfflineRequestIsRetried() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        TyreProduct product = new TyreProduct(
                "TYRE-1", "Road Star", "90/90-12", new BigDecimal("100.00"), 10);
        TyreSale existing = new TyreSale(
                owner, product, 2, new BigDecimal("125.00"), LocalDate.now(), 20);
        CreateSaleRequest request = new CreateSaleRequest();
        request.setProductId(productId);
        request.setQuantity(2);
        request.setSellingPrice(new BigDecimal("125.00"));
        request.setSoldAt(LocalDate.now());
        request.setClientRequestId(requestId);
        request.setClientOwnerId(userId);

        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(users.findByIdForUpdate(userId)).thenReturn(Optional.of(owner));
        when(sales.findByOwner_IdAndOfflineRequestId(userId, requestId)).thenReturn(Optional.of(existing));

        TyreSaleResponse response = service.recordSale(request);

        assertEquals(2, response.quantity());
        verify(sales, never()).save(any());
        verify(products, never()).findById(any());
    }
}
