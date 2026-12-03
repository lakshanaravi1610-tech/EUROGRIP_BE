package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.TyreOrder;
import in.eurogrip.connect.entity.TyreOrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record TyreOrderResponse(
        UUID id,
        String phoneNumber,
        TyreOrderStatus status,
        BigDecimal subtotal,
        BigDecimal discountPercent,
        BigDecimal discountAmount,
        BigDecimal total,
        Instant createdAt,
        List<OrderItemResponse> items) {

    public static TyreOrderResponse from(TyreOrder order) {
        return new TyreOrderResponse(
                order.getId(),
                order.getOwner().getPhoneNumber(),
                order.getStatus(),
                order.getSubtotal(),
                order.getDiscountPercent(),
                order.getDiscountAmount(),
                order.getTotal(),
                order.getCreatedAt(),
                order.getItems().stream().map(OrderItemResponse::from).toList());
    }

    public boolean hasDiscount() {
        return discountAmount.signum() > 0;
    }
}
