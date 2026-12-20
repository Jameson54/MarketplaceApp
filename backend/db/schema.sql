CREATE TABLE IF NOT EXISTS users (
    user_id              SERIAL PRIMARY KEY,
    login                VARCHAR(255) NOT NULL UNIQUE,
    nickname             VARCHAR(100),
    phone                VARCHAR(50),
    vk_link              VARCHAR(500),
    discord              VARCHAR(255),
    servers              TEXT DEFAULT '',
    registration_date    TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    password_hash        VARCHAR(255),
    avatar_url           VARCHAR(500),
    last_profile_update  TIMESTAMP,
    last_password_change TIMESTAMP
);

CREATE TABLE IF NOT EXISTS listings (
    id               SERIAL PRIMARY KEY,
    user_id          INTEGER REFERENCES users (user_id) ON DELETE CASCADE,
    seller_nickname  VARCHAR(100),
    seller_phone     VARCHAR(50),
    seller_vk        VARCHAR(500),
    seller_discord   VARCHAR(255),
    seller_servers   TEXT,
    listing_server   VARCHAR(10),
    category         VARCHAR(50),
    title            VARCHAR(500),
    description      TEXT,
    price            NUMERIC(15, 2),
    price_display    VARCHAR(100),
    media_id         TEXT,
    media_type       VARCHAR(20),
    show_contacts    TEXT DEFAULT '',
    created_at       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS listing_views (
    id         SERIAL PRIMARY KEY,
    listing_id INTEGER,
    user_id    BIGINT,
    viewed_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_listing_views_listing ON listing_views (listing_id);
CREATE INDEX IF NOT EXISTS idx_listing_views_user ON listing_views (user_id);

CREATE TABLE IF NOT EXISTS chat_messages (
    id              BIGSERIAL PRIMARY KEY,
    server          VARCHAR(10) NOT NULL,
    user_id         BIGINT NOT NULL,
    sender_nickname VARCHAR(100) NOT NULL,
    text            TEXT NOT NULL,
    timestamp       BIGINT NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_chat_messages_server ON chat_messages (server, timestamp);
