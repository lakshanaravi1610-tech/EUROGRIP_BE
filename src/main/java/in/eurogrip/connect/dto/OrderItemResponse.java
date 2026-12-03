package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.TyreOrderItem;
import java.math.BigDecimal;
import java.util.UUID;

public record OrderItemResponse(
        UUID productId,
        String sku,
        String model,
        String tyreSize,
        int quantity,
        BigDecimal unitPrice,
        BigDecimal lineTotal) {

    public static OrderItemResponse from(TyreOrderItem item) {
        return new OrderItemResponse(
                item.getProduct().getId(),
                item.getSku(),
                item.getModel(),
                item.getTyreSize(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getLineTotal());
    }
}
