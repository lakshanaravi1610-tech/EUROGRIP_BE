package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.TyreProduct;
import java.util.UUID;
import java.util.Optional;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TyreProductRepository extends JpaRepository<TyreProduct, UUID> {

    @Query("""
            select product from TyreProduct product
            where product.active = true
              and (:search = '' or
                   lower(product.sku) like lower(concat('%', :search, '%')) or
                   lower(product.model) like lower(concat('%', :search, '%')) or
                   lower(product.tyreSize) like lower(concat('%', :search, '%')))
            """)
    Page<TyreProduct> findAvailable(@Param("search") String search, Pageable pageable);

    boolean existsBySku(String sku);

    boolean existsBySkuAndIdNot(String sku, UUID id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select product from TyreProduct product where product.id = :id")
    Optional<TyreProduct> findByIdForUpdate(@Param("id") UUID id);
}
