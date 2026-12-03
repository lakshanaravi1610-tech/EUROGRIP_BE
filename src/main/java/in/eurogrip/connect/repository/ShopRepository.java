package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.Shop;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopRepository extends JpaRepository<Shop, UUID> {

    Optional<Shop> findByOwner_Id(UUID ownerId);
}
