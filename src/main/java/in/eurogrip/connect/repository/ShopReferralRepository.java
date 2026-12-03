package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.ShopReferral;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopReferralRepository extends JpaRepository<ShopReferral, UUID> {

    long countByReferrer_Id(UUID referrerId);
}
