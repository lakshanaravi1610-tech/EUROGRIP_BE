package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.ProgramEconomicsForm;
import in.eurogrip.connect.service.ProgramEconomicsService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ProgramEconomicsController {

    private final ProgramEconomicsService economicsService;

    public ProgramEconomicsController(ProgramEconomicsService economicsService) {
        this.economicsService = economicsService;
    }

    @GetMapping("/admin/economics")
    public String economics(Model model) {
        model.addAttribute("form", ProgramEconomicsForm.from(economicsService.currentSettingsForAdmin()));
        model.addAttribute("report", economicsService.reportForAdmin());
        return "admin/economics";
    }

    @PostMapping("/admin/economics")
    public String update(
            @Valid @ModelAttribute("form") ProgramEconomicsForm form,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("report", economicsService.reportForAdmin());
            return "admin/economics";
        }
        economicsService.updateForAdmin(form);
        redirectAttributes.addFlashAttribute("economicsSaved", true);
        return "redirect:/admin/economics";
    }
}
