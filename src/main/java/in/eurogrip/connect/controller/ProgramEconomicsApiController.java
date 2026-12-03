package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.ProgramEconomicsForm;
import in.eurogrip.connect.dto.ProgramEconomicsReport;
import in.eurogrip.connect.service.ProgramEconomicsService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/economics")
public class ProgramEconomicsApiController {

    private final ProgramEconomicsService economicsService;

    public ProgramEconomicsApiController(ProgramEconomicsService economicsService) {
        this.economicsService = economicsService;
    }

    @GetMapping
    public ProgramEconomicsReport current() {
        return economicsService.reportForAdmin();
    }

    @PutMapping
    public ProgramEconomicsReport update(@Valid @RequestBody ProgramEconomicsForm form) {
        return economicsService.updateForAdmin(form);
    }
}
