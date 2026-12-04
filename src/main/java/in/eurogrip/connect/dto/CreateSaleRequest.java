package in.eurogrip.connect.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class CreateSaleRequest {

    @NotNull
    private UUID productId;

    @NotNull
    @Min(1)
    @Max(100)
    private Integer quantity;

    @NotNull
    @DecimalMin("0.01")
    private BigDecimal sellingPrice;

    @NotNull
    @PastOrPresent
    private LocalDate soldAt;

    private UUID clientRequestId;
    private UUID clientOwnerId;

    // Optional details of the rider; the service checks and tidies them.
    private String customerName;
    private String customerPhone;
    private String vehicleNumber;

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getVehicleNumber() {
        return vehicleNumber;
    }

    public void setVehicleNumber(String vehicleNumber) {
        this.vehicleNumber = vehicleNumber;
    }

    public UUID getProductId() {
        return productId;
    }

    public void setProductId(UUID productId) {
        this.productId = productId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public LocalDate getSoldAt() {
        return soldAt;
    }

    public void setSoldAt(LocalDate soldAt) {
        this.soldAt = soldAt;
    }

    public UUID getClientRequestId() {
        return clientRequestId;
    }

    public void setClientRequestId(UUID clientRequestId) {
        this.clientRequestId = clientRequestId;
    }

    public UUID getClientOwnerId() {
        return clientOwnerId;
    }

    public void setClientOwnerId(UUID clientOwnerId) {
        this.clientOwnerId = clientOwnerId;
    }
}
