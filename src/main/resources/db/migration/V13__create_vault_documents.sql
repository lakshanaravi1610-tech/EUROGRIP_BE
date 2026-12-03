CREATE TABLE vault_documents (
    id uuid PRIMARY KEY DEFAULT gen_random_uuid(),
    owner_user_id uuid NOT NULL REFERENCES app_users(id) ON DELETE CASCADE,
    storage_path varchar(255) NOT NULL UNIQUE,
    original_name varchar(120) NOT NULL,
    content_type varchar(100) NOT NULL,
    size_bytes bigint NOT NULL CHECK (size_bytes BETWEEN 1 AND 5242880),
    uploaded_at timestamptz NOT NULL DEFAULT now()
);

CREATE INDEX vault_documents_owner_uploaded_idx
    ON vault_documents (owner_user_id, uploaded_at DESC);

ALTER TABLE vault_documents ENABLE ROW LEVEL SECURITY;

CREATE POLICY vault_documents_read_own ON vault_documents
    FOR SELECT
    USING (owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid);

CREATE POLICY vault_documents_create_own ON vault_documents
    FOR INSERT
    WITH CHECK (
        owner_user_id = NULLIF(current_setting('app.user_id', true), '')::uuid
        AND current_setting('app.user_role', true) = 'MECHANIC'
    );
