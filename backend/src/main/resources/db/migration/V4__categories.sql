CREATE TABLE IF NOT EXISTS categories (
    id      BIGSERIAL   PRIMARY KEY,
    user_id BIGINT      NOT NULL REFERENCES users(id),
    name    VARCHAR(50) NOT NULL,
    color   VARCHAR(7),
    CONSTRAINT uk_categories_user_name UNIQUE (user_id, name)
);

CREATE TABLE IF NOT EXISTS note_categories (
    note_id     BIGINT NOT NULL REFERENCES notes(id),
    category_id BIGINT NOT NULL REFERENCES categories(id),
    PRIMARY KEY (note_id, category_id)
);
