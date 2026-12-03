package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.CreateOrderRequest;
import in.eurogrip.connect.dto.OrderItemRequest;
import in.eurogrip.connect.dto.TyreOrderResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.TyreOrder;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.TyreOrderRepository;
import in.eurogrip.connect.repository.TyreProductRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class TyreOrderServiceTest {

    @Mock
    private TyreOrderRepository orders;

    @Mock
    private TyreProductRepository products;

    @Mock
    private ShopUserRepository users;

    @Mock
    private RlsContextService rlsContext;

    @Mock
    private SubscriptionService subscriptionService;

    @InjectMocks
    private TyreOrderService service;

    @Test
    void appliesPremiumDiscountUsingServerPriceAndSnapshotsOrderTotals() {
        UUID userId = UUID.randomUUID();
        UUID productId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        TyreProduct product = org.mockito.Mockito.mock(TyreProduct.class);
        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(subscriptionService.currentDiscountPercent()).thenReturn(new BigDecimal("10.00"));
        when(products.findByIdForUpdate(productId)).thenReturn(Optional.of(product));
        when(product.isActive()).thenReturn(true);
        when(product.getStockQuantity()).thenReturn(10);
        when(product.getPrice()).thenReturn(new BigDecimal("100.00"));
        when(product.getSku()).thenReturn("TYRE-1");
        when(product.getModel()).thenReturn("Road Star");
        when(product.getTyreSize()).thenReturn("90/90-12");
        when(users.getReferenceById(userId)).thenReturn(owner);
        when(orders.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        OrderItemRequest item = new OrderItemRequest();
        item.setProductId(productId);
        item.setQuantity(2);
        CreateOrderRequest request = new CreateOrderRequest();
        request.setItems(List.of(item));

        TyreOrderResponse response = service.placeOrder(request);

        assertEquals(new BigDecimal("200.00"), response.subtotal());
        assertEquals(new BigDecimal("10.00"), response.discountPercent());
        assertEquals(new BigDecimal("20.00"), response.discountAmount());
        assertEquals(new BigDecimal("180.00"), response.total());
        assertEquals(new BigDecimal("90.00"), response.items().get(0).unitPrice());
    }

    @Test
    void returnsExistingOrderWhenAnOfflineRequestIsRetried() {
        UUID userId = UUID.randomUUID();
        UUID requestId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        TyreOrder existing = new TyreOrder(
                owner, new BigDecimal("200.00"), BigDecimal.ZERO, new BigDecimal("200.00"));
        CreateOrderRequest request = new CreateOrderRequest();
        request.setClientRequestId(requestId);
        request.setClientOwnerId(userId);

        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(orders.findByOwner_IdAndOfflineRequestId(userId, requestId)).thenReturn(Optional.of(existing));

        TyreOrderResponse response = service.placeOrder(request);

        assertEquals(new BigDecimal("200.00"), response.total());
        verify(orders, never()).save(any());
        verify(products, never()).findByIdForUpdate(any());
    }

    @Test
    void rejectsOfflineOrderFromAnotherShopBeforeLookingUpARequestId() {
        UUID userId = UUID.randomUUID();
        CreateOrderRequest request = new CreateOrderRequest();
        request.setClientRequestId(UUID.randomUUID());
        request.setClientOwnerId(UUID.randomUUID());
        when(rlsContext.setCurrentUserContext("MECHANIC", "ADMIN"))
                .thenReturn(new ShopPrincipal(userId, "+919876543210", UserRole.MECHANIC));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> service.placeOrder(request));

        assertEquals(403, exception.getStatusCode().value());
        verify(orders, never()).findByOwner_IdAndOfflineRequestId(any(), any());
    }
}
