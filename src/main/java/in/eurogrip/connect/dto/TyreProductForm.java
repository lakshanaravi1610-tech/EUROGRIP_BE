package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.TyreProduct;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.util.Locale;
import java.util.UUID;

public class TyreProductForm {

    private UUID id;

    @NotBlank
    @Size(max = 40)
    private String sku;

    @NotBlank
    @Size(max = 120)
    private String model;

    @NotBlank
    @Size(max = 40)
    private String tyreSize;

    @NotNull
    @DecimalMin(value = "0.01")
    private BigDecimal price;

    @Min(0)
    private int stockQuantity;

    private boolean active = true;

    public static TyreProductForm from(TyreProduct product) {
        TyreProductForm form = new TyreProductForm();
        form.setId(product.getId());
        form.setSku(product.getSku());
        form.setModel(product.getModel());
        form.setTyreSize(product.getTyreSize());
        form.setPrice(product.getPrice());
        form.setStockQuantity(product.getStockQuantity());
        form.setActive(product.isActive());
        return form;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku == null ? null : sku.trim().toUpperCase(Locale.ROOT);
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model == null ? null : model.trim();
    }

    public String getTyreSize() {
        return tyreSize;
    }

    public void setTyreSize(String tyreSize) {
        this.tyreSize = tyreSize == null ? null : tyreSize.trim();
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public int getStockQuantity() {
        return stockQuantity;
    }

    public void setStockQuantity(int stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
