package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.TyreProductForm;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.repository.TyreProductRepository;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class TyreProductService {

    private final TyreProductRepository products;
    private final RlsContextService rlsContext;

    public TyreProductService(TyreProductRepository products, RlsContextService rlsContext) {
        this.products = products;
        this.rlsContext = rlsContext;
    }

    @Transactional(readOnly = true)
    public Page<TyreProduct> findAvailable(String search, Pageable pageable) {
        rlsContext.setCurrentUserContext("MECHANIC", "ADMIN");
        return products.findAvailable(search == null ? "" : search.trim(), pageable);
    }

    @Transactional(readOnly = true)
    public Page<TyreProduct> findAllForAdmin(Pageable pageable) {
        rlsContext.setCurrentUserContext("ADMIN");
        return products.findAll(pageable);
    }

    @Transactional(readOnly = true)
    public TyreProduct findForAdmin(UUID id) {
        rlsContext.setCurrentUserContext("ADMIN");
        return products.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tyre product not found."));
    }

    @Transactional
    public TyreProduct saveForAdmin(TyreProductForm form) {
        rlsContext.setCurrentUserContext("ADMIN");
        boolean duplicateSku = form.getId() == null
                ? products.existsBySku(form.getSku())
                : products.existsBySkuAndIdNot(form.getSku(), form.getId());
        if (duplicateSku) {
            throw new DuplicateTyreSkuException();
        }

        TyreProduct product;
        if (form.getId() == null) {
            product = new TyreProduct(
                    form.getSku(), form.getModel(), form.getTyreSize(),
                    form.getPrice(), form.getStockQuantity());
        } else {
            product = products.findById(form.getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Tyre product not found."));
            product.update(
                    form.getSku(), form.getModel(), form.getTyreSize(),
                    form.getPrice(), form.getStockQuantity(), form.isActive());
        }
        return products.save(product);
    }

}
