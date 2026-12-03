package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.Reward;
import in.eurogrip.connect.entity.RewardCategory;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.UUID;

public class RewardForm {

    private UUID id;

    @NotBlank
    @Size(max = 120)
    private String name;

    @NotBlank
    @Size(max = 500)
    private String description;

    @NotNull
    private RewardCategory category;

    @Min(1)
    private long pointsCost;

    @Min(0)
    private int stockQuantity;

    private boolean active = true;

    public static RewardForm from(Reward reward) {
        RewardForm form = new RewardForm();
        form.setId(reward.getId());
        form.setName(reward.getName());
        form.setDescription(reward.getDescription());
        form.setCategory(reward.getCategory());
        form.setPointsCost(reward.getPointsCost());
        form.setStockQuantity(reward.getStockQuantity());
        form.setActive(reward.isActive());
        return form;
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name == null ? null : name.trim(); }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description == null ? null : description.trim(); }
    public RewardCategory getCategory() { return category; }
    public void setCategory(RewardCategory category) { this.category = category; }
    public long getPointsCost() { return pointsCost; }
    public void setPointsCost(long pointsCost) { this.pointsCost = pointsCost; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
