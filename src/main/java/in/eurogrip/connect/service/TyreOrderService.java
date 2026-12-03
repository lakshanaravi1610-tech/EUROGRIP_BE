package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.CreateOrderRequest;
import in.eurogrip.connect.dto.OrderItemRequest;
import in.eurogrip.connect.dto.TyreOrderResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.TyreOrder;
import in.eurogrip.connect.entity.TyreOrderItem;
import in.eurogrip.connect.entity.TyreOrderStatus;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.TyreOrderRepository;
import in.eurogrip.connect.repository.TyreProductRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TyreOrderService {

    private final TyreOrderRepository orders;
    private final TyreProductRepository products;
    private final ShopUserRepository users;
    private final RlsContextService rlsContext;
    private final SubscriptionService subscriptionService;

    public TyreOrderService(
            TyreOrderRepository orders,
            TyreProductRepository products,
            ShopUserRepository users,
            RlsContextService rlsContext,
            SubscriptionService subscriptionService) {
        this.orders = orders;
        this.products = products;
        this.users = users;
        this.rlsContext = rlsContext;
        this.subscriptionService = subscriptionService;
    }

    @Transactional
    public TyreOrderResponse placeOrder(CreateOrderRequest request) {
        if (request == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose at least one tyre.");
        }
        validateOfflineIdentity(request.getClientRequestId(), request.getClientOwnerId());
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        if (request.getClientRequestId() != null) {
            if (!principal.userId().equals(request.getClientOwnerId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This offline order belongs to another shop.");
            }
            var existing = orders.findByOwner_IdAndOfflineRequestId(
                    principal.userId(), request.getClientRequestId());
            if (existing.isPresent()) {
                return TyreOrderResponse.from(existing.get());
            }
        }
        Map<UUID, Integer> quantities = aggregateQuantities(request);
        if (quantities.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose at least one tyre.");
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal total = BigDecimal.ZERO;
        BigDecimal discountPercent = subscriptionService.currentDiscountPercent();
        BigDecimal discountMultiplier = BigDecimal.ONE.subtract(
                discountPercent.divide(new BigDecimal("100"), 4, RoundingMode.HALF_UP));
        List<TyreOrderItem> items = new ArrayList<>();
        for (Map.Entry<UUID, Integer> entry : quantities.entrySet()) {
            TyreProduct product = products.findByIdForUpdate(entry.getKey())
                    .orElseThrow(() -> stockUnavailable());
            int quantity = entry.getValue();
            if (!product.isActive() || product.getStockQuantity() < quantity) {
                throw stockUnavailable();
            }
            product.reserveStock(quantity);
            BigDecimal regularLineTotal = product.getPrice().multiply(BigDecimal.valueOf(quantity));
            BigDecimal discountedUnitPrice = product.getPrice().multiply(discountMultiplier)
                    .setScale(2, RoundingMode.HALF_UP);
            subtotal = subtotal.add(regularLineTotal);
            total = total.add(discountedUnitPrice.multiply(BigDecimal.valueOf(quantity)));
            items.add(new TyreOrderItem(product, quantity, discountedUnitPrice));
        }

        ShopUser owner = users.getReferenceById(principal.userId());
        TyreOrder order = new TyreOrder(owner, subtotal, discountPercent, total);
        order.setOfflineRequestId(request.getClientRequestId());
        items.forEach(order::addItem);
        return TyreOrderResponse.from(orders.save(order));
    }

    @Transactional(readOnly = true)
    public Page<TyreOrderResponse> findOrderResponsesForCurrentUser(Pageable pageable) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        return orders.findByOwner_Id(principal.userId(), pageable).map(TyreOrderResponse::from);
    }

    @Transactional(readOnly = true)
    public Page<TyreOrderResponse> findOrderResponsesForAdmin(Pageable pageable) {
        rlsContext.setCurrentUserContext("ADMIN");
        return orders.findAll(pageable).map(TyreOrderResponse::from);
    }

    @Transactional(readOnly = true)
    public TyreOrderResponse findForCurrentUser(UUID orderId) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        TyreOrder order = orders.findByIdAndOwner_Id(orderId, principal.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        return TyreOrderResponse.from(order);
    }

    @Transactional
    public TyreOrderResponse updateStatusForAdmin(UUID orderId, TyreOrderStatus nextStatus) {
        rlsContext.setCurrentUserContext("ADMIN");
        TyreOrder order = orders.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found."));
        try {
            order.advanceTo(nextStatus);
        } catch (IllegalStateException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, exception.getMessage());
        }
        return TyreOrderResponse.from(order);
    }

    private Map<UUID, Integer> aggregateQuantities(CreateOrderRequest request) {
        Map<UUID, Integer> quantities = new TreeMap<>();
        if (request.getItems() == null) {
            return quantities;
        }
        for (OrderItemRequest item : request.getItems()) {
            if (item.getProductId() == null || item.getQuantity() < 0 || item.getQuantity() > 100) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order quantities must be from 0 to 100.");
            }
            if (item.getQuantity() == 0) {
                continue;
            }
            int totalQuantity = quantities.merge(item.getProductId(), item.getQuantity(), Integer::sum);
            if (totalQuantity > 100) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Maximum 100 of each tyre per order.");
            }
        }
        return quantities;
    }

    private static ResponseStatusException stockUnavailable() {
        return new ResponseStatusException(HttpStatus.CONFLICT, "One or more tyres are no longer available.");
    }

    private static void validateOfflineIdentity(UUID requestId, UUID ownerId) {
        if ((requestId == null) != (ownerId == null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Offline request identity is incomplete.");
        }
    }
}
