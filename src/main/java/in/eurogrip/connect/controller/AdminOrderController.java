package in.eurogrip.connect.controller;

import in.eurogrip.connect.entity.TyreOrderStatus;
import in.eurogrip.connect.service.TyreOrderService;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminOrderController {

    private final TyreOrderService orderService;

    public AdminOrderController(TyreOrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/admin/orders")
    public String orders(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            Model model) {
        model.addAttribute("orders", orderService.findOrderResponsesForAdmin(pageable));
        return "admin/orders";
    }

    @PostMapping("/admin/orders/{id}/status")
    public String updateStatus(
            @PathVariable UUID id,
            @RequestParam TyreOrderStatus status) {
        orderService.updateStatusForAdmin(id, status);
        return "redirect:/admin/orders";
    }
}
