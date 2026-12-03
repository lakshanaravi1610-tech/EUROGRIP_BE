package in.eurogrip.connect.service;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import in.eurogrip.connect.dto.TyreProductForm;
import in.eurogrip.connect.repository.TyreProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;

class TyreProductServiceTest {

    private final TyreProductRepository products = mock(TyreProductRepository.class);
    private final JdbcTemplate jdbcTemplate = mock(JdbcTemplate.class);
    private final RlsContextService rlsContext = new RlsContextService(jdbcTemplate);
    private final TyreProductService service = new TyreProductService(products, rlsContext);

    @AfterEach
    void clearAuthentication() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void rejectsInventoryWritesWithoutAdminAuthentication() {
        assertThrows(AccessDeniedException.class,
                () -> service.saveForAdmin(new TyreProductForm()));

        verify(products, never()).save(org.mockito.ArgumentMatchers.any());
    }
}
