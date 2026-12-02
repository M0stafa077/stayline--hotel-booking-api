CREATE TABLE hotel (
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    name VARCHAR(200) NOT NULL,
    city VARCHAR(100) NOT NULL
);

CREATE TABLE room (
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    hotel_id UUID NOT NULL REFERENCES hotel (id),
    number VARCHAR(10) NOT NULL,
    type VARCHAR(20) NOT NULL CHECK (type IN ('DOUBLE_ROOM', 'SEA_VIEW', 'SUITE')),
    price_per_night NUMERIC(10, 2) NOT NULL CHECK (price_per_night > 0),
    UNIQUE (hotel_id, number)
);

CREATE TABLE booking (
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    room_id UUID NOT NULL REFERENCES room (id),
    guest_name VARCHAR(200) NOT NULL,
    guest_email VARCHAR(320) NOT NULL,
    check_in DATE NOT NULL,
    check_out DATE NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('CONFIRMED', 'CANCELLED')),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    CHECK (check_out > check_in)
);

CREATE INDEX booking_room_dates_idx ON booking (room_id, check_in, check_out);
