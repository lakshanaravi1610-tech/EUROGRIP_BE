package in.eurogrip.connect.dto;

import in.eurogrip.connect.entity.VaultDocument;
import java.time.Instant;
import java.util.UUID;

public record VaultDocumentResponse(
        UUID id,
        String originalName,
        String contentType,
        long sizeBytes,
        Instant uploadedAt,
        String downloadUrl) {

    public static VaultDocumentResponse from(VaultDocument document) {
        return new VaultDocumentResponse(
                document.getId(),
                document.getOriginalName(),
                document.getContentType(),
                document.getSizeBytes(),
                document.getUploadedAt(),
                "/api/vault/documents/" + document.getId());
    }
}
