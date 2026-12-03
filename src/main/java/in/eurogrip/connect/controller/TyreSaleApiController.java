package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.CreateSaleRequest;
import in.eurogrip.connect.dto.SaleSummary;
import in.eurogrip.connect.dto.TyreSaleResponse;
import in.eurogrip.connect.service.TyreSaleService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/sales")
public class TyreSaleApiController {

    private final TyreSaleService saleService;

    public TyreSaleApiController(TyreSaleService saleService) {
        this.saleService = saleService;
    }

    @GetMapping
    public Page<TyreSaleResponse> mySales(@PageableDefault(size = 20) Pageable pageable) {
        return saleService.findSalesForCurrentUser(pageable);
    }

    @GetMapping("/summary")
    public SaleSummary summary() {
        return saleService.summaryForCurrentUser();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TyreSaleResponse recordSale(@Valid @RequestBody CreateSaleRequest request) {
        return saleService.recordSale(request);
    }
}
