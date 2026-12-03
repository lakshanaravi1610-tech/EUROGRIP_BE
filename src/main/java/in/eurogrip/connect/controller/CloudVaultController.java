package in.eurogrip.connect.controller;

import in.eurogrip.connect.service.TyreOrderService;
import in.eurogrip.connect.service.TyreSaleService;
import in.eurogrip.connect.service.VaultDocumentService;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CloudVaultController {

    private final TyreSaleService saleService;
    private final TyreOrderService orderService;
    private final VaultDocumentService documentService;
    private final MessageSource messageSource;

    public CloudVaultController(
            TyreSaleService saleService,
            TyreOrderService orderService,
            VaultDocumentService documentService,
            MessageSource messageSource) {
        this.saleService = saleService;
        this.orderService = orderService;
        this.documentService = documentService;
        this.messageSource = messageSource;
    }

    @GetMapping("/mechanic/vault")
    public String vault(@RequestParam(defaultValue = "false") boolean uploaded, Model model) {
        model.addAttribute("sales", saleService.findSalesForCurrentUser(
                PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "soldAt"))));
        model.addAttribute("orders", orderService.findOrderResponsesForCurrentUser(
                PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "createdAt"))));
        model.addAttribute("documents", documentService.findForCurrentUser(
                PageRequest.of(0, 8, Sort.by(Sort.Direction.DESC, "uploadedAt"))));
        model.addAttribute("documentStorageConfigured", documentService.isStorageConfigured());
        if (uploaded) {
            model.addAttribute("vaultNotice", message("vault.uploaded"));
        }
        return "mechanic/vault";
    }

    @PostMapping("/mechanic/vault/documents")
    public String uploadDocument(@RequestParam("file") MultipartFile file, RedirectAttributes redirectAttributes) {
        try {
            documentService.upload(file);
            redirectAttributes.addFlashAttribute("vaultNotice", message("vault.uploaded"));
        } catch (ResponseStatusException exception) {
            redirectAttributes.addFlashAttribute("vaultError", message(errorMessageKey(exception)));
        }
        return "redirect:/mechanic/vault";
    }

    private String message(String key) {
        return messageSource.getMessage(key, null, LocaleContextHolder.getLocale());
    }

    private static String errorMessageKey(ResponseStatusException exception) {
        if ("vault.uploadReadFailed".equals(exception.getReason())) {
            return "vault.uploadReadFailed";
        }
        int status = exception.getStatusCode().value();
        if (status == HttpStatus.PAYLOAD_TOO_LARGE.value()) {
            return "vault.uploadTooLarge";
        }
        if (status == HttpStatus.UNSUPPORTED_MEDIA_TYPE.value()) {
            return "vault.uploadType";
        }
        if (status == HttpStatus.SERVICE_UNAVAILABLE.value()) {
            return "vault.storageUnavailable";
        }
        if (status == HttpStatus.BAD_GATEWAY.value()) {
            return "vault.storageFailed";
        }
        return "vault.uploadInvalid";
    }
}
