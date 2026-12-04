package in.eurogrip.connect.controller;

import in.eurogrip.connect.dto.VaultDocumentResponse;
import in.eurogrip.connect.dto.VaultStatus;
import in.eurogrip.connect.service.VaultDocumentService;
import in.eurogrip.connect.service.VaultDocumentService.DownloadedDocument;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/vault")
public class VaultDocumentApiController {

    private final VaultDocumentService documentService;

    public VaultDocumentApiController(VaultDocumentService documentService) {
        this.documentService = documentService;
    }

    @GetMapping("/status")
    public VaultStatus status() {
        return new VaultStatus(documentService.isStorageConfigured());
    }

    @GetMapping("/documents")
    public Page<VaultDocumentResponse> documents(@PageableDefault(size = 20) Pageable pageable) {
        return documentService.findForCurrentUser(pageable);
    }

    @PostMapping(path = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<VaultDocumentResponse> upload(@RequestParam("file") MultipartFile file) {
        VaultDocumentResponse document = documentService.upload(file);
        return ResponseEntity.created(URI.create(document.downloadUrl()))
                .cacheControl(CacheControl.noStore())
                .body(document);
    }

    @GetMapping("/documents/{documentId}")
    public ResponseEntity<byte[]> download(@PathVariable UUID documentId) {
        DownloadedDocument document = documentService.downloadForCurrentUser(documentId);
        ContentDisposition disposition = ContentDisposition.attachment()
                .filename(document.originalName(), StandardCharsets.UTF_8)
                .build();
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(document.contentType()))
                .contentLength(document.contents().length)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .cacheControl(CacheControl.noStore())
                .body(document.contents());
    }
}
