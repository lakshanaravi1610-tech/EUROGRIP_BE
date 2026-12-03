package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.TyreOrderStatus;
import jakarta.validation.constraints.NotNull;

public record OrderStatusRequest(@NotNull TyreOrderStatus status) {
}
