-- BCrypt hash of a shop's password. Admin passwords come from the server configuration, and
-- accounts created before password sign-in have none.
ALTER TABLE app_users ADD COLUMN password_hash varchar(100);
