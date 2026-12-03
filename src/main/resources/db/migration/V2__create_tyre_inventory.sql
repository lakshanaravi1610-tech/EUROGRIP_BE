CREATE TABLE tyre_products (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    sku varchar(40) NOT NULL UNIQUE,
    model varchar(120) NOT NULL,
    tyre_size varchar(40) NOT NULL,
    price numeric(12, 2) NOT NULL CHECK (price > 0),
    stock_quantity integer NOT NULL DEFAULT 0 CHECK (stock_quantity >= 0),
    active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now(),
    updated_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX tyre_products_active_model_idx ON tyre_products (active, model);

ALTER TABLE tyre_products ENABLE ROW LEVEL SECURITY;

CREATE POLICY tyre_products_catalog_read ON tyre_products
    FOR SELECT
    USING (
        active = true
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE POLICY tyre_products_admin_manage ON tyre_products
    FOR ALL
    USING (current_setting('app.user_role', true) = 'ADMIN')
    WITH CHECK (current_setting('app.user_role', true) = 'ADMIN');
