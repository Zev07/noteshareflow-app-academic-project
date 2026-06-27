CREATE TABLE IF NOT EXISTS comments (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id),
    note_id     BIGINT       NOT NULL REFERENCES notes(id),
    content     TEXT         NOT NULL,
    created_at  TIMESTAMP
);
