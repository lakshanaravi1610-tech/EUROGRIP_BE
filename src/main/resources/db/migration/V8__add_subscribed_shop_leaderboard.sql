CREATE POLICY shops_create_own ON shops
    FOR INSERT
    WITH CHECK (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        AND current_setting('app.user_role', true) = 'MECHANIC'
    );

CREATE POLICY shops_update_own_or_admin ON shops
    FOR UPDATE
    USING (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    )
    WITH CHECK (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE INDEX tyre_sales_sold_owner_idx ON tyre_sales (sold_at, owner_user_id);

CREATE FUNCTION public.subscription_leaderboard(
    p_from_date date,
    p_to_date date,
    p_state varchar(100),
    p_city varchar(100),
    p_metric varchar(10),
    p_limit integer,
    p_offset integer
)
RETURNS TABLE (
    rank_position bigint,
    shop_name varchar(160),
    city varchar(100),
    state varchar(100),
    tyres_sold bigint,
    profit numeric,
    points_earned bigint
)
LANGUAGE sql
STABLE
SECURITY DEFINER
SET search_path = pg_catalog, public
AS $leaderboard$
    WITH sales_totals AS (
        SELECT owner_user_id,
               sum(quantity)::bigint AS tyres_sold,
               sum(profit) AS profit,
               sum(points_awarded)::bigint AS points_earned
        FROM public.tyre_sales
        WHERE sold_at BETWEEN p_from_date AND p_to_date
        GROUP BY owner_user_id
    ),
    ranked_shops AS (
        SELECT shops.name AS shop_name,
               shops.city,
               shops.state,
               coalesce(sales_totals.tyres_sold, 0)::bigint AS tyres_sold,
               coalesce(sales_totals.profit, 0)::numeric AS profit,
               coalesce(sales_totals.points_earned, 0)::bigint AS points_earned,
               row_number() OVER (
                   ORDER BY
                       CASE WHEN p_metric = 'profit' THEN coalesce(sales_totals.profit, 0) END DESC,
                       CASE WHEN p_metric = 'sales' THEN coalesce(sales_totals.tyres_sold, 0) END DESC,
                       CASE WHEN p_metric = 'profit' THEN coalesce(sales_totals.tyres_sold, 0) END DESC,
                       CASE WHEN p_metric = 'sales' THEN coalesce(sales_totals.profit, 0) END DESC,
                       shops.id
               ) AS rank_position
        FROM public.shop_subscriptions subscriptions
        JOIN public.app_users users
          ON users.id = subscriptions.owner_user_id
         AND users.role = 'MECHANIC'
        JOIN public.shops shops ON shops.owner_user_id = users.id
        LEFT JOIN sales_totals ON sales_totals.owner_user_id = users.id
        WHERE subscriptions.status = 'ACTIVE'
          AND current_setting('app.user_role', true) IN ('MECHANIC', 'ADMIN')
          AND (p_state IS NULL OR lower(btrim(shops.state)) = lower(btrim(p_state)))
          AND (p_city IS NULL OR lower(btrim(shops.city)) = lower(btrim(p_city)))
    )
    SELECT rank_position, shop_name, city, state, tyres_sold, profit, points_earned
    FROM ranked_shops
    WHERE rank_position > greatest(p_offset, 0)
    ORDER BY rank_position
    LIMIT least(greatest(p_limit, 1), 101);
$leaderboard$;
