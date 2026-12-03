package in.eurogrip.connect.controller;

import in.eurogrip.connect.service.TyreProductService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class TyreCatalogueController {

    private final TyreProductService productService;

    public TyreCatalogueController(TyreProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/mechanic/catalogue")
    public String catalogue(
            @RequestParam(defaultValue = "") String q,
            @PageableDefault(size = 20, sort = "model") Pageable pageable,
            Model model) {
        model.addAttribute("products", productService.findAvailable(q, pageable));
        model.addAttribute("search", q);
        return "mechanic/catalogue";
    }
}
