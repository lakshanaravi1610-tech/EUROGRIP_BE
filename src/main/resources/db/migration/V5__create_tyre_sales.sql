CREATE TABLE tyre_sales (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_user_id uuid NOT NULL REFERENCES app_users(id),
    product_id uuid NOT NULL REFERENCES tyre_products(id) ON DELETE RESTRICT,
    sku_snapshot varchar(40) NOT NULL,
    model_snapshot varchar(120) NOT NULL,
    tyre_size_snapshot varchar(40) NOT NULL,
    quantity integer NOT NULL CHECK (quantity BETWEEN 1 AND 100),
    unit_cost numeric(12, 2) NOT NULL CHECK (unit_cost > 0),
    selling_price numeric(12, 2) NOT NULL CHECK (selling_price > 0),
    profit numeric(14, 2) NOT NULL,
    points_awarded integer NOT NULL CHECK (points_awarded >= 0),
    sold_at date NOT NULL,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX tyre_sales_owner_sold_at_idx ON tyre_sales (owner_user_id, sold_at DESC);

ALTER TABLE tyre_sales ENABLE ROW LEVEL SECURITY;

CREATE POLICY tyre_sales_read_own_or_admin ON tyre_sales
    FOR SELECT
    USING (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE POLICY tyre_sales_create_own ON tyre_sales
    FOR INSERT
    WITH CHECK (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        AND current_setting('app.user_role', true) IN ('MECHANIC', 'ADMIN')
    );
