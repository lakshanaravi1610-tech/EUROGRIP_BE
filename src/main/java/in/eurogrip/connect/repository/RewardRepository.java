package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.Reward;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RewardRepository extends JpaRepository<Reward, UUID> {

    Page<Reward> findByActiveTrueAndStockQuantityGreaterThanOrderByNameAsc(int stockQuantity, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select reward from Reward reward where reward.id = :id")
    Optional<Reward> findByIdForUpdate(@Param("id") UUID id);
}
