ALTER TABLE notes ADD COLUMN is_public BOOLEAN NOT NULL DEFAULT FALSE;
CREATE INDEX idx_notes_is_public ON notes (is_public) WHERE is_public = TRUE AND deleted_at IS NULL;
