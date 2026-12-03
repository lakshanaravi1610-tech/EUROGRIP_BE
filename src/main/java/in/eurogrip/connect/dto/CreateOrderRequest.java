package in.eurogrip.connect.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class CreateOrderRequest {

    @NotEmpty
    @Size(max = 20)
    @Valid
    private List<OrderItemRequest> items = new ArrayList<>();

    private UUID clientRequestId;
    private UUID clientOwnerId;

    public List<OrderItemRequest> getItems() {
        return items;
    }

    public void setItems(List<OrderItemRequest> items) {
        this.items = items == null ? new ArrayList<>() : items;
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
