-- Existing v0.4 database only. Execute once; a new database uses schema.sql instead.
ALTER TABLE lecture ADD COLUMN cover_key VARCHAR(24) NOT NULL DEFAULT 'auto' CHECK(cover_key IN('auto','technology','architecture','notebook','library','lecture-hall')) AFTER category;
