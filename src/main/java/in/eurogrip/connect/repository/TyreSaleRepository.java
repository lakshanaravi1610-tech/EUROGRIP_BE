package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.TyreSale;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TyreSaleRepository extends JpaRepository<TyreSale, UUID> {

    Optional<TyreSale> findByOwner_IdAndOfflineRequestId(UUID ownerId, UUID offlineRequestId);

    Page<TyreSale> findByOwner_IdOrderBySoldAtDescCreatedAtDesc(UUID ownerId, Pageable pageable);

    long countByOwner_Id(UUID ownerId);

    @Query("select sum(sale.quantity) from TyreSale sale where sale.owner.id = :ownerId")
    Long sumQuantityByOwner(@Param("ownerId") UUID ownerId);

    @Query("select sum(sale.profit) from TyreSale sale where sale.owner.id = :ownerId")
    BigDecimal sumProfitByOwner(@Param("ownerId") UUID ownerId);

    @Query("select sum(sale.pointsAwarded) from TyreSale sale where sale.owner.id = :ownerId")
    Long sumPointsByOwner(@Param("ownerId") UUID ownerId);
}
