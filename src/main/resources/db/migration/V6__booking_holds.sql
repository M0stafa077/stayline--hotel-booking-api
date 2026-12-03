ALTER TABLE booking DROP CONSTRAINT booking_status_check;
ALTER TABLE booking ADD CONSTRAINT booking_status_check CHECK (status IN ('HELD', 'CONFIRMED', 'CANCELLED', 'EXPIRED'));

ALTER TABLE booking ADD COLUMN expires_at TIMESTAMPTZ;
ALTER TABLE booking ADD CONSTRAINT booking_hold_expiry CHECK (status <> 'HELD' OR expires_at IS NOT NULL);

ALTER TABLE booking DROP CONSTRAINT booking_no_overlap;
ALTER TABLE booking ADD CONSTRAINT booking_no_overlap
    EXCLUDE USING gist (room_id WITH =, daterange(check_in, check_out, '[)') WITH &&)
    WHERE (status IN ('HELD', 'CONFIRMED'));
