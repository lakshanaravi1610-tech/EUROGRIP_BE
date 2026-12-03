CREATE TABLE program_economics (
    id integer PRIMARY KEY CHECK (id = 1),
    business_unit_revenue numeric(14, 2) NOT NULL CHECK (business_unit_revenue >= 0),
    budget_percent numeric(4, 2) NOT NULL CHECK (budget_percent BETWEEN 1.50 AND 2.00),
    subscription_discount_spend numeric(14, 2) NOT NULL DEFAULT 0 CHECK (subscription_discount_spend >= 0),
    rewards_spend numeric(14, 2) NOT NULL DEFAULT 0 CHECK (rewards_spend >= 0),
    hosting_spend numeric(14, 2) NOT NULL DEFAULT 0 CHECK (hosting_spend >= 0),
    field_activation_spend numeric(14, 2) NOT NULL DEFAULT 0 CHECK (field_activation_spend >= 0),
    updated_at timestamptz NOT NULL DEFAULT now()
);

INSERT INTO program_economics (id, business_unit_revenue, budget_percent)
VALUES (1, 0, 1.50);

ALTER TABLE program_economics ENABLE ROW LEVEL SECURITY;

CREATE POLICY program_economics_admin_read ON program_economics
    FOR SELECT
    USING (current_setting('app.user_role', true) = 'ADMIN');

CREATE POLICY program_economics_admin_update ON program_economics
    FOR UPDATE
    USING (current_setting('app.user_role', true) = 'ADMIN')
    WITH CHECK (current_setting('app.user_role', true) = 'ADMIN');
