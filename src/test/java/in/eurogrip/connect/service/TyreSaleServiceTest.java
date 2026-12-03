package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.CreateSaleRequest;
import in.eurogrip.connect.dto.TyreSaleResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.entity.TyreSale;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.TyreProductRepository;
import in.eurogrip.connect.repository.TyreSaleRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TyreSaleServiceTest {

    @Mock
    private TyreSaleRepository sales;

    @Mock
    private TyreProductRepository products;

    @Mock
    private ShopUserRepository users;

    @Mock
    private RlsContextService rlsContext;

    @InjectMocks
    private TyreSaleService service;

    @Test
    void recordsProfitAgainstCatalogueCostAndAwardsTenPointsPerTyre() {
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

        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(products.findById(productId)).thenReturn(Optional.of(product));
        when(users.getReferenceById(userId)).thenReturn(owner);
        when(sales.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        TyreSaleResponse response = service.recordSale(request);

        assertEquals(new BigDecimal("50.00"), response.profit());
        assertEquals(20, response.pointsAwarded());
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
        when(sales.findByOwner_IdAndOfflineRequestId(userId, requestId)).thenReturn(Optional.of(existing));

        TyreSaleResponse response = service.recordSale(request);

        assertEquals(2, response.quantity());
        verify(sales, never()).save(any());
        verify(products, never()).findById(any());
    }
}
