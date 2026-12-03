package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.TyreProduct;
import java.math.BigDecimal;
import java.util.UUID;

public record TyreProductResponse(
        UUID id,
        String sku,
        String model,
        String tyreSize,
        BigDecimal price,
        int stockQuantity,
        boolean available) {

    public static TyreProductResponse from(TyreProduct product) {
        return new TyreProductResponse(
                product.getId(),
                product.getSku(),
                product.getModel(),
                product.getTyreSize(),
                product.getPrice(),
                product.getStockQuantity(),
                product.isActive() && product.getStockQuantity() > 0);
    }
}
