package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.CreateSaleRequest;
import in.eurogrip.connect.dto.SaleSummary;
import in.eurogrip.connect.dto.TyreSaleResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.TyreOrderStatus;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.entity.TyreSale;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.TyreOrderRepository;
import in.eurogrip.connect.repository.TyreProductRepository;
import in.eurogrip.connect.repository.TyreSaleRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TyreSaleService {

    private static final int POINTS_PER_TYRE = 10;

    private final TyreSaleRepository sales;
    private final TyreOrderRepository orders;
    private final TyreProductRepository products;
    private final ShopUserRepository users;
    private final RlsContextService rlsContext;

    public TyreSaleService(
            TyreSaleRepository sales,
            TyreOrderRepository orders,
            TyreProductRepository products,
            ShopUserRepository users,
            RlsContextService rlsContext) {
        this.sales = sales;
        this.orders = orders;
        this.products = products;
        this.users = users;
        this.rlsContext = rlsContext;
    }

    @Transactional
    public TyreSaleResponse recordSale(CreateSaleRequest request) {
        if (request == null
                || request.getProductId() == null
                || request.getQuantity() == null
                || request.getQuantity() < 1
                || request.getQuantity() > 100
                || request.getSellingPrice() == null
                || request.getSellingPrice().signum() <= 0
                || request.getSoldAt() == null
                || request.getSoldAt().isAfter(LocalDate.now())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Check the sale details and try again.");
        }
        validateOfflineIdentity(request.getClientRequestId(), request.getClientOwnerId());
        SaleCustomer customer = SaleCustomer.of(
                request.getCustomerName(), request.getCustomerPhone(), request.getVehicleNumber());
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        if (request.getClientRequestId() != null && !principal.userId().equals(request.getClientOwnerId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This offline sale belongs to another shop.");
        }
        // Held until commit, so two sales from one shop cannot both claim the same delivered tyres.
        ShopUser owner = users.findByIdForUpdate(principal.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shop account not found."));
        if (request.getClientRequestId() != null) {
            var existing = sales.findByOwner_IdAndOfflineRequestId(
                    principal.userId(), request.getClientRequestId());
            if (existing.isPresent()) {
                return TyreSaleResponse.from(existing.get());
            }
        }
        TyreProduct product = products.findById(request.getProductId())
                .filter(TyreProduct::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tyre product not found."));
        int quantity = request.getQuantity();
        int points = pointsEligibleUnits(principal.userId(), request.getProductId(), quantity) * POINTS_PER_TYRE;
        TyreSale sale = new TyreSale(
                owner, product, quantity, request.getSellingPrice(), request.getSoldAt(), points);
        sale.setOfflineRequestId(request.getClientRequestId());
        sale.setCustomer(customer.name(), customer.phone(), customer.vehicle());
        return TyreSaleResponse.from(sales.save(sale));
    }

    @Transactional(readOnly = true)
    public Page<TyreSaleResponse> findSalesForCurrentUser(Pageable pageable) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        return sales.findByOwner_IdOrderBySoldAtDescCreatedAtDesc(principal.userId(), pageable)
                .map(TyreSaleResponse::from);
    }

    @Transactional(readOnly = true)
    public SaleSummary summaryForCurrentUser() {
        UUID ownerId = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN").userId();
        Long quantity = sales.sumQuantityByOwner(ownerId);
        BigDecimal profit = sales.sumProfitByOwner(ownerId);
        Long points = sales.sumPointsByOwner(ownerId);
        return new SaleSummary(
                sales.countByOwner_Id(ownerId),
                quantity == null ? 0 : quantity,
                profit == null ? BigDecimal.ZERO : profit,
                points == null ? 0 : points);
    }

    /*
     * Sales are self-reported, so only tyres the shop received through a delivered Eurogrip order
     * earn points, and each delivered tyre earns them once. Other sales are recorded without points.
     */
    private int pointsEligibleUnits(UUID ownerId, UUID productId, int quantity) {
        Long delivered = orders.sumUnitsByOwnerProductAndStatus(ownerId, productId, TyreOrderStatus.DELIVERED);
        Long points = sales.sumPointsByOwnerAndProduct(ownerId, productId);
        long unclaimed = (delivered == null ? 0 : delivered) - (points == null ? 0 : points) / POINTS_PER_TYRE;
        return (int) Math.max(0, Math.min(quantity, unclaimed));
    }

    private static void validateOfflineIdentity(UUID requestId, UUID ownerId) {
        if ((requestId == null) != (ownerId == null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Offline request identity is incomplete.");
        }
    }
}
