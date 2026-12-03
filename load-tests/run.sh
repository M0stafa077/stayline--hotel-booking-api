#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."

VUS=${VUS:-100}
ROOMS=${ROOMS:-50}

db() {
    docker exec -i stayline-db psql -U postgres -d stayline -v ON_ERROR_STOP=1 -qtA "$@"
}

if ! curl -sf -o /dev/null http://localhost:8080/hotels; then
    echo "Stayline is not running on localhost:8080" >&2
    exit 1
fi

db -c "TRUNCATE booking_fee, booking; DELETE FROM users WHERE email LIKE 'load-%@stayline.test';"
docker exec stayline-redis redis-cli DEL stayline:holds > /dev/null

docker compose run --rm -e VUS="$VUS" -e ROOMS="$ROOMS" k6 run --quiet /scripts/double-booking.js

echo "double bookings: $(db < load-tests/double-bookings.sql)"
echo "rooms booked more than once: $(db -c "SELECT count(*) FROM (SELECT room_id FROM booking WHERE status IN ('HELD', 'CONFIRMED') GROUP BY room_id HAVING count(*) > 1) t;")"
echo "max bookings for one room: $(db -c "SELECT coalesce(max(n), 0) FROM (SELECT count(*) n FROM booking WHERE status IN ('HELD', 'CONFIRMED') GROUP BY room_id) t;")"
