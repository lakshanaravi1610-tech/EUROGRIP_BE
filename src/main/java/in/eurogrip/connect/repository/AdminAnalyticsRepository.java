package in.eurogrip.connect.repository;

import in.eurogrip.connect.entity.ShopUser;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

public interface AdminAnalyticsRepository extends Repository<ShopUser, UUID> {

    @Query(value = "SELECT count(*) FROM app_users WHERE role = 'MECHANIC'", nativeQuery = true)
    long countShops();

    @Query(value = """
            SELECT count(*)
            FROM app_users users
            WHERE users.role = 'MECHANIC'
              AND (EXISTS (
                SELECT 1 FROM tyre_sales
                WHERE tyre_sales.owner_user_id = users.id
                  AND tyre_sales.sold_at >= :salesSince
            )
            OR EXISTS (
                SELECT 1 FROM tyre_orders
                WHERE tyre_orders.owner_user_id = users.id
                  AND tyre_orders.created_at >= :ordersSince
            ))
            """, nativeQuery = true)
    long countActiveShops(
            @Param("salesSince") LocalDate salesSince,
            @Param("ordersSince") Instant ordersSince);

    @Query(value = "SELECT count(*) FROM shop_subscriptions WHERE status = 'ACTIVE'", nativeQuery = true)
    long countActivePremiumShops();

    @Query(value = """
            SELECT count(*)
            FROM (
                SELECT owner_user_id
                FROM tyre_orders
                GROUP BY owner_user_id
                HAVING count(*) >= 2
            ) repeat_order_shops
            """, nativeQuery = true)
    long countRepeatOrderShops();

    @Query(value = "SELECT count(*) FROM shop_referrals", nativeQuery = true)
    long countVerifiedRecommendations();

    @Query(value = """
            SELECT COALESCE(sum(quantity), 0)::bigint
            FROM tyre_sales
            WHERE sold_at >= :periodStart
            """, nativeQuery = true)
    long sumTyreUnitsSince(@Param("periodStart") LocalDate periodStart);

    @Query(value = """
            SELECT COALESCE(NULLIF(btrim(shops.state), ''), 'Not set') AS "region",
                   COALESCE(sum(sales.quantity), 0)::bigint AS "tyreUnits",
                   COALESCE(sum(sales.profit), 0)::numeric AS "profit"
            FROM tyre_sales sales
            LEFT JOIN shops ON shops.owner_user_id = sales.owner_user_id
            WHERE sales.sold_at >= :periodStart
            GROUP BY COALESCE(NULLIF(btrim(shops.state), ''), 'Not set')
            ORDER BY sum(sales.quantity) DESC, "region"
            """, nativeQuery = true)
    List<RegionAnalyticsProjection> salesByRegionSince(@Param("periodStart") LocalDate periodStart);

    @Query(value = """
            SELECT model_snapshot AS "model",
                   tyre_size_snapshot AS "tyreSize",
                   sum(quantity)::bigint AS "tyreUnits"
            FROM tyre_sales
            WHERE sold_at >= :periodStart
            GROUP BY model_snapshot, tyre_size_snapshot
            ORDER BY sum(quantity) DESC, model_snapshot, tyre_size_snapshot
            LIMIT :limit
            """, nativeQuery = true)
    List<TopTyreAnalyticsProjection> topTyresSince(
            @Param("periodStart") LocalDate periodStart,
            @Param("limit") int limit);

    @Query(value = """
            SELECT count(DISTINCT users.id)::bigint AS "eligibleShops",
                   COALESCE(sum(CASE
                       WHEN sales.sold_at >= users.created_at::date - 30
                        AND sales.sold_at < users.created_at::date
                       THEN sales.quantity ELSE 0 END), 0)::bigint AS "unitsBeforeJoining",
                   COALESCE(sum(CASE
                       WHEN sales.sold_at >= users.created_at::date
                        AND sales.sold_at < users.created_at::date + 30
                       THEN sales.quantity ELSE 0 END), 0)::bigint AS "unitsAfterJoining",
                   COALESCE(sum(CASE
                       WHEN sales.sold_at >= users.created_at::date - 30
                        AND sales.sold_at < users.created_at::date
                       THEN sales.profit ELSE 0 END), 0)::numeric AS "profitBeforeJoining",
                   COALESCE(sum(CASE
                       WHEN sales.sold_at >= users.created_at::date
                        AND sales.sold_at < users.created_at::date + 30
                       THEN sales.profit ELSE 0 END), 0)::numeric AS "profitAfterJoining"
            FROM app_users users
            LEFT JOIN tyre_sales sales
              ON sales.owner_user_id = users.id
             AND sales.sold_at >= users.created_at::date - 30
             AND sales.sold_at < users.created_at::date + 30
            WHERE users.role = 'MECHANIC'
              AND users.created_at::date <= current_date - 30
            """, nativeQuery = true)
    CampaignAnalyticsProjection campaignEffectiveness();
}
