package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.TyreProductForm;
import in.eurogrip.connect.entity.TyreProduct;
import in.eurogrip.connect.service.DuplicateTyreSkuException;
import in.eurogrip.connect.service.TyreProductService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AdminInventoryController {

    private final TyreProductService productService;

    public AdminInventoryController(TyreProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/admin/inventory")
    public String inventory(
            @PageableDefault(size = 50, sort = "model") Pageable pageable,
            Model model) {
        model.addAttribute("products", productService.findAllForAdmin(pageable));
        return "admin/inventory";
    }

    @GetMapping("/admin/inventory/new")
    public String newProduct(Model model) {
        model.addAttribute("form", new TyreProductForm());
        model.addAttribute("editing", false);
        return "admin/inventory-form";
    }

    @GetMapping("/admin/inventory/{id}/edit")
    public String editProduct(@PathVariable UUID id, Model model) {
        TyreProduct product = productService.findForAdmin(id);
        model.addAttribute("form", TyreProductForm.from(product));
        model.addAttribute("editing", true);
        return "admin/inventory-form";
    }

    @PostMapping("/admin/inventory")
    public String saveProduct(
            @Valid @ModelAttribute("form") TyreProductForm form,
            BindingResult bindingResult,
            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("editing", form.getId() != null);
            return "admin/inventory-form";
        }
        try {
            productService.saveForAdmin(form);
            return "redirect:/admin/inventory";
        } catch (DuplicateTyreSkuException exception) {
            bindingResult.rejectValue("sku", "duplicate");
            model.addAttribute("editing", form.getId() != null);
            return "admin/inventory-form";
        }
    }
}
