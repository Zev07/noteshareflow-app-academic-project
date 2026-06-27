CREATE TABLE IF NOT EXISTS saved_notes (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users(id),
    note_id     BIGINT       NOT NULL REFERENCES notes(id),
    saved_at    TIMESTAMP
);
