package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import in.eurogrip.connect.dto.VaultDocumentResponse;
import in.eurogrip.connect.entity.ShopUser;
import in.eurogrip.connect.entity.UserRole;
import in.eurogrip.connect.entity.VaultDocument;
import in.eurogrip.connect.repository.ShopUserRepository;
import in.eurogrip.connect.repository.VaultDocumentRepository;
import in.eurogrip.connect.security.ShopPrincipal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class VaultDocumentServiceTest {

    @Mock
    private VaultDocumentRepository documents;

    @Mock
    private ShopUserRepository users;

    @Mock
    private RlsContextService rlsContext;

    @Mock
    private SupabaseDocumentStorageClient storage;

    @InjectMocks
    private VaultDocumentService service;

    @Test
    void uploadsValidPdfToTheAuthenticatedShopsStoragePath() {
        UUID userId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        byte[] contents = new byte[] {0x25, 0x50, 0x44, 0x46, 0x2d, 0x31};
        MockMultipartFile file = new MockMultipartFile("file", "invoice.pdf", "application/pdf", contents);
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(storage.isConfigured()).thenReturn(true);
        when(users.getReferenceById(userId)).thenReturn(owner);
        when(documents.saveAndFlush(any(VaultDocument.class))).thenAnswer(invocation -> invocation.getArgument(0));

        VaultDocumentResponse response = service.upload(file);

        ArgumentCaptor<String> path = ArgumentCaptor.forClass(String.class);
        verify(storage).upload(path.capture(), eq(contents), eq("application/pdf"));
        assertTrue(path.getValue().startsWith("shops/" + userId + "/"));
        assertTrue(path.getValue().endsWith(".pdf"));
        ArgumentCaptor<VaultDocument> saved = ArgumentCaptor.forClass(VaultDocument.class);
        verify(documents).saveAndFlush(saved.capture());
        assertEquals("invoice.pdf", response.originalName());
        assertEquals("application/pdf", response.contentType());
        assertEquals(contents.length, response.sizeBytes());
        assertEquals("invoice.pdf", saved.getValue().getOriginalName());
        assertSame(owner, saved.getValue().getOwner());
    }

    @Test
    void rejectsFilesWhoseContentDoesNotMatchTheAllowedType() {
        UUID userId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        MockMultipartFile file = new MockMultipartFile(
                "file", "invoice.pdf", "application/pdf", new byte[] {0x01, 0x02, 0x03});
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(storage.isConfigured()).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.upload(file));

        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, exception.getStatusCode());
        verify(storage, never()).upload(anyString(), any(byte[].class), anyString());
    }

    @Test
    void rejectsDocumentsLargerThanFiveMegabytesBeforeUploading() {
        UUID userId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        MockMultipartFile file = new MockMultipartFile(
                "file", "invoice.pdf", "application/pdf", new byte[5 * 1024 * 1024 + 1]);
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class, () -> service.upload(file));

        assertEquals(HttpStatus.PAYLOAD_TOO_LARGE, exception.getStatusCode());
        verify(storage, never()).upload(anyString(), any(byte[].class), anyString());
    }

    @Test
    void doesNotDownloadAnotherShopsDocument() {
        UUID userId = UUID.randomUUID();
        UUID documentId = UUID.randomUUID();
        ShopUser owner = new ShopUser("+919876543210", UserRole.MECHANIC);
        when(rlsContext.setCurrentUserContext("MECHANIC"))
                .thenReturn(new ShopPrincipal(userId, owner.getPhoneNumber(), UserRole.MECHANIC));
        when(documents.findByIdAndOwner_Id(documentId, userId)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class, () -> service.downloadForCurrentUser(documentId));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(storage, never()).download(anyString());
    }
}
