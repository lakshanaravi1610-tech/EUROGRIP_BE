package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.CreateOrderRequest;
import in.eurogrip.connect.dto.OrderItemRequest;
import in.eurogrip.connect.service.TyreOrderService;
import in.eurogrip.connect.service.TyreProductService;
import in.eurogrip.connect.service.SubscriptionService;
import jakarta.validation.Valid;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;

@Controller
public class MechanicOrderController {

    private final TyreOrderService orderService;
    private final TyreProductService productService;
    private final SubscriptionService subscriptionService;
    private final MessageSource messageSource;

    public MechanicOrderController(
            TyreOrderService orderService,
            TyreProductService productService,
            SubscriptionService subscriptionService,
            MessageSource messageSource) {
        this.orderService = orderService;
        this.productService = productService;
        this.subscriptionService = subscriptionService;
        this.messageSource = messageSource;
    }

    @GetMapping("/mechanic/orders/new")
    public String newOrder(
            @RequestParam(defaultValue = "") String q,
            @PageableDefault(size = 20, sort = "model") Pageable pageable,
            Model model) {
        var catalogue = productService.findAvailable(q, pageable);
        CreateOrderRequest form = new CreateOrderRequest();
        form.setItems(catalogue.getContent().stream()
                .map(product -> {
                    OrderItemRequest item = new OrderItemRequest();
                    item.setProductId(product.getId());
                    return item;
                })
                .toList());
        model.addAttribute("form", form);
        model.addAttribute("catalogue", catalogue);
        model.addAttribute("search", q);
        model.addAttribute("discountPercent", subscriptionService.currentDiscountPercent());
        return "mechanic/order-form";
    }

    @PostMapping("/mechanic/orders")
    public String placeOrder(
            @Valid @ModelAttribute("form") CreateOrderRequest form,
            BindingResult bindingResult,
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "0") int page,
            Model model) {
        if (bindingResult.hasErrors()) {
            return showOrderForm(form, q, page, model);
        }
        try {
            orderService.placeOrder(form);
            return "redirect:/mechanic/orders?placed=true";
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode().is4xxClientError()) {
                String key = exception.getStatusCode().value() == HttpStatus.CONFLICT.value()
                        ? "order.stockError"
                        : "order.invalidError";
                model.addAttribute("orderError", messageSource.getMessage(
                        key, null, LocaleContextHolder.getLocale()));
                return showOrderForm(form, q, page, model);
            }
            throw exception;
        }
    }

    @GetMapping("/mechanic/orders")
    public String orders(
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @RequestParam(defaultValue = "false") boolean placed,
            Model model) {
        model.addAttribute("orders", orderService.findOrderResponsesForCurrentUser(pageable));
        model.addAttribute("placed", placed);
        return "mechanic/orders";
    }

    private String showOrderForm(CreateOrderRequest form, String q, int page, Model model) {
        model.addAttribute("form", form);
        model.addAttribute("catalogue", productService.findAvailable(q, productPage(page)));
        model.addAttribute("search", q);
        model.addAttribute("discountPercent", subscriptionService.currentDiscountPercent());
        return "mechanic/order-form";
    }

    private static PageRequest productPage(int page) {
        return PageRequest.of(Math.max(0, Math.min(page, 100000)), 20, Sort.by("model").ascending());
    }
}
