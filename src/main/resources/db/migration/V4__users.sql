CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    email VARCHAR(320) NOT NULL,
    password_hash VARCHAR(100) NOT NULL,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('GUEST', 'ADMIN')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE UNIQUE INDEX users_email_idx ON users (lower(email));

ALTER TABLE booking
    ADD COLUMN user_id UUID NOT NULL REFERENCES users (id),
    DROP COLUMN guest_name,
    DROP COLUMN guest_email;

CREATE INDEX booking_user_idx ON booking (user_id);
