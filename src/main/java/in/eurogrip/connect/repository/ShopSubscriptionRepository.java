package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.ShopSubscription;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopSubscriptionRepository extends JpaRepository<ShopSubscription, UUID> {

    Optional<ShopSubscription> findByOwner_Id(UUID ownerId);

    @Override
    @EntityGraph(attributePaths = "owner")
    Page<ShopSubscription> findAll(Pageable pageable);
}
