BEGIN;

UPDATE listings l
SET user_id = u.user_id
FROM users u
WHERE l.user_id IS NULL
  AND l.seller_telegram_id = u.telegram_id;

UPDATE users
SET username = 'user_' || user_id
WHERE username IS NULL OR btrim(username) = '';

ALTER TABLE users ALTER COLUMN username SET NOT NULL;

DO $$
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.columns
        WHERE table_schema = 'public' AND table_name = 'users' AND column_name = 'username'
    ) THEN
        ALTER TABLE users RENAME COLUMN username TO login;
    END IF;
END $$;

DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM pg_constraint WHERE conname = 'users_login_key'
    ) THEN
        ALTER TABLE users ADD CONSTRAINT users_login_key UNIQUE (login);
    END IF;
END $$;

ALTER TABLE users DROP COLUMN IF EXISTS telegram_id;
ALTER TABLE users DROP COLUMN IF EXISTS telegram_username;

ALTER TABLE listings DROP COLUMN IF EXISTS seller_telegram_id;
ALTER TABLE listings DROP COLUMN IF EXISTS seller_username;

DROP TABLE IF EXISTS auth_codes;
DROP TABLE IF EXISTS warnings;

COMMIT;
