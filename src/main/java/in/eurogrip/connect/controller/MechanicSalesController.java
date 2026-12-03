package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.CreateSaleRequest;
import in.eurogrip.connect.service.TyreProductService;
import in.eurogrip.connect.service.TyreSaleService;
import jakarta.validation.Valid;
import java.time.LocalDate;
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
public class MechanicSalesController {

    private final TyreSaleService saleService;
    private final TyreProductService productService;
    private final MessageSource messageSource;

    public MechanicSalesController(
            TyreSaleService saleService, TyreProductService productService, MessageSource messageSource) {
        this.saleService = saleService;
        this.productService = productService;
        this.messageSource = messageSource;
    }

    @GetMapping("/mechanic/sales")
    public String sales(
            @PageableDefault(size = 20) Pageable pageable,
            @RequestParam(defaultValue = "false") boolean saved,
            Model model) {
        model.addAttribute("form", newSaleForm());
        populatePage(model, pageable);
        model.addAttribute("saved", saved);
        return "mechanic/sales";
    }

    @PostMapping("/mechanic/sales")
    public String recordSale(
            @Valid @ModelAttribute("form") CreateSaleRequest form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            populatePage(model, PageRequest.of(0, 20, Sort.by("soldAt").descending()));
            return "mechanic/sales";
        }
        try {
            saleService.recordSale(form);
            return "redirect:/mechanic/sales?saved=true";
        } catch (ResponseStatusException exception) {
            if (exception.getStatusCode().is4xxClientError()) {
                String key = exception.getStatusCode().value() == HttpStatus.NOT_FOUND.value()
                        ? "sales.productUnavailable"
                        : "sales.invalid";
                model.addAttribute("saleError", messageSource.getMessage(
                        key, null, LocaleContextHolder.getLocale()));
                populatePage(model, PageRequest.of(0, 20, Sort.by("soldAt").descending()));
                return "mechanic/sales";
            }
            throw exception;
        }
    }

    private CreateSaleRequest newSaleForm() {
        CreateSaleRequest form = new CreateSaleRequest();
        form.setSoldAt(LocalDate.now());
        return form;
    }

    private void populatePage(Model model, Pageable pageable) {
        model.addAttribute("sales", saleService.findSalesForCurrentUser(pageable));
        model.addAttribute("summary", saleService.summaryForCurrentUser());
        model.addAttribute("products", productService.findAvailable(
                "", PageRequest.of(0, 100, Sort.by("model").ascending())));
    }
}
