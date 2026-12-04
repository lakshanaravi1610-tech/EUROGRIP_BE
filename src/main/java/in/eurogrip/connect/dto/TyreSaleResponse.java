package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.TyreSale;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record TyreSaleResponse(
        UUID id,
        UUID productId,
        String sku,
        String model,
        String tyreSize,
        int quantity,
        BigDecimal unitCost,
        BigDecimal sellingPrice,
        BigDecimal profit,
        int pointsAwarded,
        LocalDate soldAt,
        String customerName,
        String customerPhone,
        String vehicleNumber) {

    public static TyreSaleResponse from(TyreSale sale) {
        return new TyreSaleResponse(
                sale.getId(),
                sale.getProduct().getId(),
                sale.getSku(),
                sale.getModel(),
                sale.getTyreSize(),
                sale.getQuantity(),
                sale.getUnitCost(),
                sale.getSellingPrice(),
                sale.getProfit(),
                sale.getPointsAwarded(),
                sale.getSoldAt(),
                sale.getCustomerName(),
                sale.getCustomerPhone(),
                sale.getVehicleNumber());
    }
}
