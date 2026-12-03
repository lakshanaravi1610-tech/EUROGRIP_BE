CREATE TABLE app_users (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    phone_number varchar(20) NOT NULL UNIQUE,
    role varchar(20) NOT NULL CHECK (role IN ('ADMIN', 'MECHANIC')),
    preferred_language varchar(5) NOT NULL DEFAULT 'en',
    theme varchar(5) NOT NULL DEFAULT 'light' CHECK (theme IN ('light', 'dark')),
    created_at timestamptz NOT NULL DEFAULT now()
);

CREATE TABLE shops (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_user_id uuid NOT NULL UNIQUE REFERENCES app_users(id),
    name varchar(160) NOT NULL,
    state varchar(100),
    city varchar(100),
    created_at timestamptz NOT NULL DEFAULT now()
);

ALTER TABLE app_users ENABLE ROW LEVEL SECURITY;
ALTER TABLE shops ENABLE ROW LEVEL SECURITY;

CREATE POLICY app_users_read_own_or_admin ON app_users
    FOR SELECT
    USING (
        id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE POLICY shops_read_own_or_admin ON shops
    FOR SELECT
    USING (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );
