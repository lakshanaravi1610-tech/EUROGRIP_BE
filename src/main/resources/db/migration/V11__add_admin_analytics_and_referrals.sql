ALTER TABLE app_users
    ADD COLUMN referral_code varchar(32);

UPDATE app_users
SET referral_code = replace(gen_random_uuid()::text, '-', '')
WHERE referral_code IS NULL;

ALTER TABLE app_users
    ALTER COLUMN referral_code SET NOT NULL;

ALTER TABLE app_users
    ADD CONSTRAINT app_users_referral_code_key UNIQUE (referral_code);

CREATE TABLE shop_referrals (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    referrer_user_id uuid NOT NULL REFERENCES app_users(id),
    referred_user_id uuid NOT NULL UNIQUE REFERENCES app_users(id),
    credited_at timestamptz NOT NULL DEFAULT now(),
    CHECK (referrer_user_id <> referred_user_id)
);

CREATE INDEX shop_referrals_referrer_idx ON shop_referrals (referrer_user_id, credited_at DESC);

ALTER TABLE shop_referrals ENABLE ROW LEVEL SECURITY;

CREATE POLICY shop_referrals_read_own_or_admin ON shop_referrals
    FOR SELECT
    USING (
        referrer_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR referred_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        OR current_setting('app.user_role', true) = 'ADMIN'
    );

CREATE FUNCTION public.record_verified_shop_referral(p_referral_code varchar)
RETURNS boolean
LANGUAGE plpgsql
SECURITY DEFINER
SET search_path = pg_catalog, public
AS $record_referral$
DECLARE
    referred_id uuid := NULLIF(current_setting('app.user_id', true), '')::uuid;
    referrer_id uuid;
BEGIN
    IF current_setting('app.user_role', true) IS DISTINCT FROM 'MECHANIC'
       OR referred_id IS NULL
       OR p_referral_code !~ '^[a-f0-9]{32}$' THEN
        RETURN false;
    END IF;

    SELECT id INTO referrer_id
    FROM public.app_users
    WHERE referral_code = p_referral_code
      AND role = 'MECHANIC';

    IF referrer_id IS NULL OR referrer_id = referred_id
       OR NOT EXISTS (
           SELECT 1 FROM public.app_users
           WHERE id = referred_id
             AND role = 'MECHANIC'
             AND created_at >= now() - interval '10 minutes'
       ) THEN
        RETURN false;
    END IF;

    INSERT INTO public.shop_referrals (referrer_user_id, referred_user_id)
    VALUES (referrer_id, referred_id)
    ON CONFLICT (referred_user_id) DO NOTHING;

    RETURN FOUND;
END;
$record_referral$;
