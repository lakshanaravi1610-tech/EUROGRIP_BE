package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.ShopUser;
import java.util.Optional;
import java.util.UUID;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ShopUserRepository extends JpaRepository<ShopUser, UUID> {

    Optional<ShopUser> findByPhoneNumber(String phoneNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select shopUser from ShopUser shopUser where shopUser.id = :id")
    Optional<ShopUser> findByIdForUpdate(@Param("id") UUID id);
}
