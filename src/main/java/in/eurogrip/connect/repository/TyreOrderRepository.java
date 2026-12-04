package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.TyreOrder;
import in.eurogrip.connect.entity.TyreOrderStatus;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TyreOrderRepository extends JpaRepository<TyreOrder, UUID> {

    Optional<TyreOrder> findByOwner_IdAndOfflineRequestId(UUID ownerId, UUID offlineRequestId);

    Page<TyreOrder> findByOwner_Id(UUID ownerId, Pageable pageable);

    @Query("select sum(item.quantity) from TyreOrderItem item "
            + "where item.order.owner.id = :ownerId and item.product.id = :productId "
            + "and item.order.status = :status")
    Long sumUnitsByOwnerProductAndStatus(
            @Param("ownerId") UUID ownerId,
            @Param("productId") UUID productId,
            @Param("status") TyreOrderStatus status);

    @EntityGraph(attributePaths = "items")
    Optional<TyreOrder> findByIdAndOwner_Id(UUID id, UUID ownerId);

    @Override
    @EntityGraph(attributePaths = "items")
    Optional<TyreOrder> findById(UUID id);
}
