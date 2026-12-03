package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.TyreOrder;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TyreOrderRepository extends JpaRepository<TyreOrder, UUID> {

    Optional<TyreOrder> findByOwner_IdAndOfflineRequestId(UUID ownerId, UUID offlineRequestId);

    Page<TyreOrder> findByOwner_Id(UUID ownerId, Pageable pageable);

    @EntityGraph(attributePaths = "items")
    Optional<TyreOrder> findByIdAndOwner_Id(UUID id, UUID ownerId);

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<TyreOrder> findById(UUID id);
}
