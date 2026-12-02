ALTER TABLE booking ADD COLUMN price_per_night NUMERIC(10, 2) NOT NULL CHECK (price_per_night > 0);

CREATE TABLE booking_fee (
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    booking_id UUID NOT NULL REFERENCES booking (id),
    type VARCHAR(20) NOT NULL CHECK (type IN ('LATE_CHECKOUT', 'MINIBAR', 'DAMAGE')),
    amount NUMERIC(10, 2) NOT NULL CHECK (amount > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX booking_fee_booking_idx ON booking_fee (booking_id);
