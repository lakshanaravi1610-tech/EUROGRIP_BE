CREATE TABLE rewards (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    name varchar(120) NOT NULL,
    description varchar(500) NOT NULL,
    category varchar(20) NOT NULL CHECK (category IN ('TOOLS', 'MERCHANDISE')),
    points_cost bigint NOT NULL CHECK (points_cost > 0),
    stock_quantity integer NOT NULL CHECK (stock_quantity >= 0),
    active boolean NOT NULL DEFAULT true,
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE reward_redemptions (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_user_id uuid NOT NULL REFERENCES app_users(id),
    reward_id uuid NOT NULL REFERENCES rewards(id) ON DELETE RESTRICT,
    reward_name_snapshot varchar(120) NOT NULL,
    reward_category_snapshot varchar(20) NOT NULL CHECK (reward_category_snapshot IN ('TOOLS', 'MERCHANDISE')),
    points_spent bigint NOT NULL CHECK (points_spent > 0),
    status varchar(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'FULFILLED', 'CANCELLED')),
    requested_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX reward_redemptions_owner_requested_idx
    ON reward_redemptions (owner_user_id, requested_at DESC);
CREATE INDEX reward_redemptions_status_requested_idx
    ON reward_redemptions (status, requested_at DESC);

ALTER TABLE rewards ENABLE ROW LEVEL SECURITY;
ALTER TABLE reward_redemptions ENABLE ROW LEVEL SECURITY;

CREATE POLICY rewards_read_active_or_admin ON rewards
    FOR SELECT
    USING (
        (active = true AND current_setting('app.user_role', true) = 'MECHANIC')
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE POLICY rewards_admin_manage_or_mechanic_reserve ON rewards
    FOR UPDATE
    USING (current_setting('app.user_role', true) IN ('MECHANIC', 'ADMIN'))
    WITH CHECK (current_setting('app.user_role', true) IN ('MECHANIC', 'ADMIN'));

CREATE POLICY rewards_admin_insert ON rewards
    FOR INSERT
    WITH CHECK (current_setting('app.user_role', true) = 'ADMIN');

CREATE FUNCTION prevent_mechanic_reward_edits() RETURNS trigger
    LANGUAGE plpgsql
AS $$
BEGIN
    IF current_setting('app.user_role', true) = 'MECHANIC'
       AND (
           NEW.id IS DISTINCT FROM OLD.id
           OR NEW.name IS DISTINCT FROM OLD.name
           OR NEW.description IS DISTINCT FROM OLD.description
           OR NEW.category IS DISTINCT FROM OLD.category
           OR NEW.points_cost IS DISTINCT FROM OLD.points_cost
           OR NEW.active IS DISTINCT FROM OLD.active
           OR NEW.stock_quantity <> OLD.stock_quantity - 1
       ) THEN
        RAISE EXCEPTION 'Mechanics may only reserve one available reward';
    END IF;
    RETURN NEW;
END;
$$;

CREATE TRIGGER rewards_mechanic_reserve_guard
    BEFORE UPDATE ON rewards
    FOR EACH ROW
    EXECUTE FUNCTION prevent_mechanic_reward_edits();

CREATE POLICY reward_redemptions_read_owner_or_admin ON reward_redemptions
    FOR SELECT
    USING (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE POLICY reward_redemptions_create_own ON reward_redemptions
    FOR INSERT
    WITH CHECK (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        AND current_setting('app.user_role', true) = 'MECHANIC'
        AND status = 'PENDING'
    );

CREATE POLICY reward_redemptions_admin_update ON reward_redemptions
    FOR UPDATE
    USING (current_setting('app.user_role', true) = 'ADMIN')
    WITH CHECK (current_setting('app.user_role', true) = 'ADMIN');
