-- Passwords were stored as plain text. bcrypt hashes from pgcrypto are read by Spring's BCryptPasswordEncoder.
CREATE EXTENSION IF NOT EXISTS pgcrypto;

UPDATE "user"
SET password = crypt(password, gen_salt('bf', 10));

ALTER TABLE "user"
    ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER';

ALTER TABLE "user"
    ADD CONSTRAINT uq_user_email UNIQUE (email);

-- One membership per user and group, also when two requests arrive at the same time.
ALTER TABLE study_groups
    ADD CONSTRAINT uq_study_groups_group_name UNIQUE (group_name);
ALTER TABLE study_group_members
    ADD CONSTRAINT uq_study_group_members UNIQUE (study_group_id, member_id);
