CREATE TABLE subscription_plans (
    id varchar(20) PRIMARY KEY,
    discount_percent numeric(5, 2) NOT NULL
        CHECK (discount_percent >= 0 AND discount_percent <= 50)
);

INSERT INTO subscription_plans (id, discount_percent) VALUES ('PREMIUM', 5.00);

CREATE TABLE shop_subscriptions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_user_id uuid NOT NULL UNIQUE REFERENCES app_users(id),
    status varchar(20) NOT NULL CHECK (status IN ('PENDING', 'ACTIVE', 'INACTIVE')),
    requested_at timestamptz NOT NULL DEFAULT now(),
    activated_at timestamptz
);

CREATE INDEX shop_subscriptions_status_requested_idx
    ON shop_subscriptions (status, requested_at DESC);

ALTER TABLE subscription_plans ENABLE ROW LEVEL SECURITY;
ALTER TABLE shop_subscriptions ENABLE ROW LEVEL SECURITY;

CREATE POLICY subscription_plans_read_authenticated ON subscription_plans
    FOR SELECT
    USING (current_setting('app.user_role', true) IN ('MECHANIC', 'ADMIN'));

CREATE POLICY subscription_plans_admin_update ON subscription_plans
    FOR UPDATE
    USING (current_setting('app.user_role', true) = 'ADMIN')
    WITH CHECK (current_setting('app.user_role', true) = 'ADMIN');

CREATE POLICY shop_subscriptions_read_owner_or_admin ON shop_subscriptions
    FOR SELECT
    USING (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE POLICY shop_subscriptions_create_own ON shop_subscriptions
    FOR INSERT
    WITH CHECK (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        AND current_setting('app.user_role', true) = 'MECHANIC'
        AND status = 'PENDING'
    );

CREATE POLICY shop_subscriptions_update_owner_or_admin ON shop_subscriptions
    FOR UPDATE
    USING (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    )
    WITH CHECK (
        (owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
            AND status = 'PENDING')
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

ALTER TABLE tyre_orders
    ADD COLUMN subtotal numeric(14, 2) NOT NULL DEFAULT 0,
    ADD COLUMN discount_percent numeric(5, 2) NOT NULL DEFAULT 0
        CHECK (discount_percent >= 0 AND discount_percent <= 50);

UPDATE tyre_orders SET subtotal = total;

ALTER TABLE tyre_orders
    ALTER COLUMN subtotal DROP DEFAULT;
