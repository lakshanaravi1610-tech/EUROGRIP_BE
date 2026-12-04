package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.AdminTyreResponse;
import in.eurogrip.connect.dto.TyreProductForm;
import in.eurogrip.connect.dto.TyreProductResponse;
import in.eurogrip.connect.service.TyreProductService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class TyreProductApiController {

    private final TyreProductService productService;

    public TyreProductApiController(TyreProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/tyres")
    public Page<TyreProductResponse> availableTyres(
            @RequestParam(defaultValue = "") String q,
            @PageableDefault(size = 20, sort = "model") Pageable pageable) {
        return productService.findAvailable(q, pageable).map(TyreProductResponse::from);
    }

    @GetMapping("/admin/tyres")
    public Page<AdminTyreResponse> inventory(@PageableDefault(size = 50, sort = "model") Pageable pageable) {
        return productService.findAllForAdmin(pageable).map(AdminTyreResponse::from);
    }

    @GetMapping("/admin/tyres/{id}")
    public AdminTyreResponse tyre(@PathVariable UUID id) {
        return AdminTyreResponse.from(productService.findForAdmin(id));
    }

    @PostMapping("/admin/tyres")
    @ResponseStatus(HttpStatus.CREATED)
    public TyreProductResponse create(@Valid @RequestBody TyreProductForm form) {
        if (form.getId() != null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Do not include an ID when creating a tyre.");
        }
        return TyreProductResponse.from(productService.saveForAdmin(form));
    }

    @PutMapping("/admin/tyres/{id}")
    public TyreProductResponse update(
            @PathVariable UUID id, @Valid @RequestBody TyreProductForm form) {
        if (form.getId() != null && !id.equals(form.getId())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Product ID does not match the URL.");
        }
        form.setId(id);
        return TyreProductResponse.from(productService.saveForAdmin(form));
    }
}
