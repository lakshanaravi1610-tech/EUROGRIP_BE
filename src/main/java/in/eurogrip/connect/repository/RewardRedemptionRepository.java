package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.RewardRedemption;
import in.eurogrip.connect.entity.RewardStatus;
import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface RewardRedemptionRepository extends JpaRepository<RewardRedemption, UUID> {

    @EntityGraph(attributePaths = {"owner", "reward"})
    Page<RewardRedemption> findByOwner_IdOrderByRequestedAtDesc(UUID ownerId, Pageable pageable);

    @Override
    @EntityGraph(attributePaths = {"owner", "reward"})
    Page<RewardRedemption> findAll(Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select redemption from RewardRedemption redemption where redemption.id = :id")
    Optional<RewardRedemption> findByIdForUpdate(@Param("id") UUID id);

    @Query("""
            select coalesce(sum(redemption.pointsSpent), 0)
            from RewardRedemption redemption
            where redemption.owner.id = :ownerId
              and redemption.status in :statuses
            """)
    Long sumCommittedPointsByOwner(
            @Param("ownerId") UUID ownerId,
            @Param("statuses") Collection<RewardStatus> statuses);
}
