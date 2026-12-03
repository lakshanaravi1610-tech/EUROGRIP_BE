package in.eurogrip.connect.service;

import in.eurogrip.connect.dto.VaultDocumentResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.VaultDocument;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.VaultDocumentRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.io.IOException;
import java.util.Locale;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

@Service
public class VaultDocumentService {

    private static final Logger LOGGER = LoggerFactory.getLogger(VaultDocumentService.class);
    private static final long MAX_FILE_SIZE = 5L * 1024 * 1024;

    private final VaultDocumentRepository documents;
    private final ShopUserRepository users;
    private final RlsContextService rlsContext;
    private final SupabaseDocumentStorageClient storage;

    public VaultDocumentService(
            VaultDocumentRepository documents,
            ShopUserRepository users,
            RlsContextService rlsContext,
            SupabaseDocumentStorageClient storage) {
        this.documents = documents;
        this.users = users;
        this.rlsContext = rlsContext;
        this.storage = storage;
    }

    @Transactional(readOnly = true)
    public Page<VaultDocumentResponse> findForCurrentUser(Pageable pageable) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        return documents.findByOwner_IdOrderByUploadedAtDesc(principal.userId(), pageable)
                .map(VaultDocumentResponse::from);
    }

    @Transactional
    public VaultDocumentResponse upload(MultipartFile file) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        if (file == null || file.isEmpty() || file.getOriginalFilename() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "vault.uploadInvalid");
        }
        if (file.getSize() > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "vault.uploadTooLarge");
        }
        if (!storage.isConfigured()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "vault.storageUnavailable");
        }

        String originalName = safeOriginalName(file.getOriginalFilename());
        byte[] contents = readContents(file);
        if (contents.length == 0 || contents.length > MAX_FILE_SIZE) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "vault.uploadTooLarge");
        }
        DocumentType type = documentType(originalName, contents);
        UUID fileId = UUID.randomUUID();
        String path = "shops/" + principal.userId() + "/" + fileId + "." + type.extension();
        storage.upload(path, contents, type.contentType());

        ShopUser owner = users.getReferenceById(principal.userId());
        VaultDocument document = new VaultDocument(
                owner, path, originalName, type.contentType(), contents.length);
        try {
            return VaultDocumentResponse.from(documents.saveAndFlush(document));
        } catch (DataAccessException exception) {
            try {
                storage.delete(path);
            } catch (ResponseStatusException cleanupException) {
                exception.addSuppressed(cleanupException);
                LOGGER.warn("Could not remove an unrecorded vault object for shop {}.", principal.userId(),
                        cleanupException);
            }
            throw exception;
        }
    }

    @Transactional(readOnly = true)
    public DownloadedDocument downloadForCurrentUser(UUID documentId) {
        ShopPrincipal principal = rlsContext.setCurrentUserContext("MECHANIC");
        VaultDocument document = documents.findByIdAndOwner_Id(documentId, principal.userId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "vault.documentNotFound"));
        byte[] contents = storage.download(document.getStoragePath());
        return new DownloadedDocument(document.getOriginalName(), document.getContentType(), contents);
    }

    public boolean isStorageConfigured() {
        return storage.isConfigured();
    }

    private static String safeOriginalName(String originalName) {
        String name = originalName.replace('\\', '/');
        name = name.substring(name.lastIndexOf('/') + 1).trim();
        if (name.isBlank() || name.length() > 120 || name.chars().anyMatch(Character::isISOControl)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "vault.uploadInvalid");
        }
        return name;
    }

    private static byte[] readContents(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "vault.uploadReadFailed", exception);
        }
    }

    private static DocumentType documentType(String name, byte[] contents) {
        String extension = name.substring(name.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
        boolean valid = switch (extension) {
            case "pdf" -> startsWith(contents, 0x25, 0x50, 0x44, 0x46, 0x2d);
            case "png" -> startsWith(contents, 0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a);
            case "jpg", "jpeg" -> startsWith(contents, 0xff, 0xd8, 0xff);
            default -> false;
        };
        if (!valid) {
            throw new ResponseStatusException(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "vault.uploadType");
        }
        String contentType = switch (extension) {
            case "pdf" -> "application/pdf";
            case "png" -> "image/png";
            default -> "image/jpeg";
        };
        return new DocumentType(extension, contentType);
    }

    private static boolean startsWith(byte[] contents, int... signature) {
        if (contents.length < signature.length) {
            return false;
        }
        for (int index = 0; index < signature.length; index++) {
            if ((contents[index] & 0xff) != signature[index]) {
                return false;
            }
        }
        return true;
    }

    private record DocumentType(String extension, String contentType) {
    }

    public record DownloadedDocument(String originalName, String contentType, byte[] contents) {
    }
}
