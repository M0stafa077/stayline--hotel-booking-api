SELECT count(*) AS double_bookings
FROM booking a
JOIN booking b ON a.room_id = b.room_id AND a.id < b.id
WHERE a.status IN ('HELD', 'CONFIRMED') AND b.status IN ('HELD', 'CONFIRMED')
AND a.check_in < b.check_out AND b.check_in < a.check_out;
