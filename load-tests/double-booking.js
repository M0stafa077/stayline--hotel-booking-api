import http from 'k6/http';
import exec from 'k6/execution';
import { Counter } from 'k6/metrics';

const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';
const VUS = Number(__ENV.VUS || 100);
const ROOMS = Number(__ENV.ROOMS || 50);
const JSON_HEADERS = { 'Content-Type': 'application/json' };

const created = new Counter('bookings_created');
const rejected = new Counter('bookings_rejected');
const failed = new Counter('bookings_failed');

export const options = {
    setupTimeout: '180s',
    summaryTrendStats: ['avg', 'p(50)', 'p(95)', 'p(99)', 'max'],
    scenarios: {
        double_booking: {
            executor: 'per-vu-iterations',
            vus: VUS,
            iterations: ROOMS,
            maxDuration: '5m',
        },
    },
    thresholds: {
        'http_req_duration{name:book}': ['max>=0'],
        'http_reqs{name:book}': ['count>=0'],
    },
};

http.setResponseCallback(http.expectedStatuses(200, 201, 409));

function day(offset) {
    const date = new Date();
    date.setUTCDate(date.getUTCDate() + offset);
    return date.toISOString().slice(0, 10);
}

function rooms() {
    const hotels = http.get(`${BASE_URL}/hotels?size=100`).json('data');
    const all = hotels.flatMap((hotel) => http.get(`${BASE_URL}/hotels/${hotel.id}/rooms?size=100`).json('data'));
    if (all.length < ROOMS) {
        throw new Error(`ROOMS=${ROOMS} but only ${all.length} rooms exist`);
    }
    return all.slice(0, ROOMS).map((room) => room.id);
}

function users() {
    const run = Date.now();
    const credentials = Array.from({ length: VUS }, (_, i) => ({
        email: `load-${run}-${i}@stayline.test`,
        password: 'load-test-password',
    }));
    http.batch(credentials.map((c) => ['POST', `${BASE_URL}/auth/register`,
        JSON.stringify({ ...c, firstName: 'Load', lastName: `User ${c.email}` }), { headers: JSON_HEADERS }]));
    const logins = http.batch(credentials.map((c) => ['POST', `${BASE_URL}/auth/login`,
        JSON.stringify(c), { headers: JSON_HEADERS }]));
    return logins.map((res) => {
        if (res.status !== 200) {
            throw new Error(`login failed: ${res.status} ${res.body}`);
        }
        return res.json('data.accessToken');
    });
}

export function setup() {
    return { rooms: rooms(), tokens: users(), checkIn: day(30), checkOut: day(33) };
}

export default function (data) {
    const roomId = data.rooms[exec.vu.iterationInScenario];
    const token = data.tokens[exec.vu.idInTest - 1];
    const res = http.post(`${BASE_URL}/bookings`,
        JSON.stringify({ roomId, checkIn: data.checkIn, checkOut: data.checkOut }),
        { headers: { ...JSON_HEADERS, Authorization: `Bearer ${token}` }, tags: { name: 'book' } });
    if (res.status === 201) {
        created.add(1);
    } else if (res.status === 409) {
        rejected.add(1);
    } else {
        failed.add(1);
    }
}

function value(data, metric, stat) {
    const m = data.metrics[metric];
    return m && m.values[stat] !== undefined ? m.values[stat] : 0;
}

export function handleSummary(data) {
    const ms = (stat) => value(data, 'http_req_duration{name:book}', stat).toFixed(1);
    const lines = [
        `VUS=${VUS} ROOMS=${ROOMS} requests=${value(data, 'http_reqs{name:book}', 'count')}`,
        `201 created:  ${value(data, 'bookings_created', 'count')} (expected ${ROOMS})`,
        `409 rejected: ${value(data, 'bookings_rejected', 'count')}`,
        `other:        ${value(data, 'bookings_failed', 'count')}`,
        `latency ms:   p50=${ms('p(50)')} p95=${ms('p(95)')} p99=${ms('p(99)')} max=${ms('max')}`,
        `requests/s:   ${value(data, 'http_reqs{name:book}', 'rate').toFixed(1)}`,
    ];
    return { stdout: lines.join('\n') + '\n' };
}
