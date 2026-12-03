CREATE TABLE tyre_orders (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_user_id uuid NOT NULL REFERENCES app_users(id),
    status varchar(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'SHIPPED', 'DELIVERED')),
    total numeric(12, 2) NOT NULL CHECK (total > 0),
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX tyre_orders_owner_created_idx ON tyre_orders (owner_user_id, created_at DESC);

CREATE TABLE tyre_order_items (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    order_id uuid NOT NULL REFERENCES tyre_orders(id) ON DELETE CASCADE,
    product_id uuid NOT NULL REFERENCES tyre_products(id) ON DELETE RESTRICT,
    sku_snapshot varchar(40) NOT NULL,
    model_snapshot varchar(120) NOT NULL,
    tyre_size_snapshot varchar(40) NOT NULL,
    unit_price numeric(12, 2) NOT NULL CHECK (unit_price > 0),
    quantity integer NOT NULL CHECK (quantity > 0)
);

ALTER TABLE tyre_orders ENABLE ROW LEVEL SECURITY;
ALTER TABLE tyre_order_items ENABLE ROW LEVEL SECURITY;

CREATE POLICY tyre_orders_read_own_or_admin ON tyre_orders
    FOR SELECT
    USING (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE POLICY tyre_orders_create_own ON tyre_orders
    FOR INSERT
    WITH CHECK (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        AND current_setting('app.user_role', true) IN ('MECHANIC', 'ADMIN')
        AND status = 'PENDING'
    );

CREATE POLICY tyre_orders_admin_update ON tyre_orders
    FOR UPDATE
    USING (current_setting('app.user_role', true) = 'ADMIN')
    WITH CHECK (current_setting('app.user_role', true) = 'ADMIN');

CREATE POLICY tyre_order_items_read_owner_or_admin ON tyre_order_items
    FOR SELECT
    USING (
        EXISTS (
            SELECT 1
            FROM tyre_orders orders
            WHERE orders.id = order_id
              AND (
                  orders.owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
                  OR current_setting('app.user_role', true) = 'ADMIN'
              )
        )
    );

CREATE POLICY tyre_order_items_create_own ON tyre_order_items
    FOR INSERT
    WITH CHECK (
        EXISTS (
            SELECT 1
            FROM tyre_orders orders
            WHERE orders.id = order_id
              AND orders.owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
              AND orders.status = 'PENDING'
        )
    );

