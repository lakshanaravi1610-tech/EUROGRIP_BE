package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.CreateOrderRequest;
import in.eurogrip.connect.dto.OrderStatusRequest;
import in.eurogrip.connect.dto.TyreOrderResponse;
import in.eurogrip.connect.service.TyreOrderService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TyreOrderApiController {

    private final TyreOrderService orderService;

    public TyreOrderApiController(TyreOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/orders")
    public Page<TyreOrderResponse> myOrders(@PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return orderService.findOrderResponsesForCurrentUser(pageable);
    }

    @GetMapping("/orders/{id}")
    public TyreOrderResponse myOrder(@PathVariable UUID id) {
        return orderService.findForCurrentUser(id);
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public TyreOrderResponse placeOrder(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.placeOrder(request);
    }

    @GetMapping("/admin/orders")
    public Page<TyreOrderResponse> allOrders(@PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return orderService.findOrderResponsesForAdmin(pageable);
    }

    @PatchMapping("/admin/orders/{id}/status")
    public TyreOrderResponse updateStatus(
            @PathVariable UUID id, @Valid @RequestBody OrderStatusRequest request) {
        return orderService.updateStatusForAdmin(id, request.status());
    }
}
