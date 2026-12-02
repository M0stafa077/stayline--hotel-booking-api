INSERT INTO hotel (name, city) VALUES
    ('Stayline Harbour', 'Alexandria'),
    ('Stayline Old Town', 'Cairo'),
    ('Stayline Red Sea', 'Hurghada');

INSERT INTO room (hotel_id, number, type, price_per_night)
SELECT h.id, (100 + n)::text, t.type, t.price
FROM hotel h
CROSS JOIN generate_series(1, 20) AS n
JOIN (VALUES
    (0, 'DOUBLE_ROOM', 90.00),
    (1, 'SEA_VIEW', 130.00),
    (2, 'SUITE', 220.00)
) AS t (slot, type, price) ON t.slot = n % 3;
