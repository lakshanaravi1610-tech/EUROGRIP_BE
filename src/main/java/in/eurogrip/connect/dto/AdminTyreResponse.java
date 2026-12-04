package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.TyreProduct;
import java.math.BigDecimal;
import java.util.UUID;

/** Full inventory view, including inactive tyres. */
public record AdminTyreResponse(
        UUID id,
        String sku,
        String model,
        String tyreSize,
        BigDecimal price,
        int stockQuantity,
        boolean active) {

    public static AdminTyreResponse from(TyreProduct product) {
        return new AdminTyreResponse(
                product.getId(),
                product.getSku(),
                product.getModel(),
                product.getTyreSize(),
                product.getPrice(),
                product.getStockQuantity(),
                product.isActive());
    }
}
