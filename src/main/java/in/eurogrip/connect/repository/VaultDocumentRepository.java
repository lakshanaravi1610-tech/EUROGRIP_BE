package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.VaultDocument;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VaultDocumentRepository extends JpaRepository<VaultDocument, UUID> {

    Page<VaultDocument> findByOwner_IdOrderByUploadedAtDesc(UUID ownerId, Pageable pageable);

    Optional<VaultDocument> findByIdAndOwner_Id(UUID id, UUID ownerId);
}
