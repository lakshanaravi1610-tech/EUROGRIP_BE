package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.CreateSaleRequest;
import in.eurogrip.connect.dto.SaleSummary;
import in.eurogrip.connect.dto.TyreSaleResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.entity.TyreSale;
import in.eurogrip.connect.repository.ShopUserRepository;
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
    private final TyreProductRepository products;
    private final ShopUserRepository users;
    private final RlsContextService rlsContext;

    public TyreSaleService(
            TyreSaleRepository sales,
            TyreProductRepository products,
            ShopUserRepository users,
            RlsContextService rlsContext) {
        this.sales = sales;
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
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        if (request.getClientRequestId() != null) {
            if (!principal.userId().equals(request.getClientOwnerId())) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This offline sale belongs to another shop.");
            }
            var existing = sales.findByOwner_IdAndOfflineRequestId(
                    principal.userId(), request.getClientRequestId());
            if (existing.isPresent()) {
                return TyreSaleResponse.from(existing.get());
            }
        }
        TyreProduct product = products.findById(request.getProductId())
                .filter(TyreProduct::isActive)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tyre product not found."));
        ShopUser owner = users.getReferenceById(principal.userId());
        int quantity = request.getQuantity();
        int points = Math.multiplyExact(quantity, POINTS_PER_TYRE);
        TyreSale sale = new TyreSale(
                owner, product, quantity, request.getSellingPrice(), request.getSoldAt(), points);
        sale.setOfflineRequestId(request.getClientRequestId());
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

    private static void validateOfflineIdentity(UUID requestId, UUID ownerId) {
        if ((requestId == null) != (ownerId == null)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Offline request identity is incomplete.");
        }
    }
}
