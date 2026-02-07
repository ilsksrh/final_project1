import http from 'k6/http';
import { check, sleep } from 'k6';
import { SharedArray } from 'k6/data';

export const options = {
    scenarios: {
        async_performance: {
            executor: 'constant-vus',
            vus: 10,
            duration: '20s',
            exec: 'asyncPerformanceTest',
        },

        idempotency_key_test: {
            executor: 'per-vu-iterations',
            vus: 1,
            iterations: 2,
            exec: 'idempotencyKeyTest',
            startTime: '25s',
        },

        duplicate_file_test: {
            executor: 'per-vu-iterations',
            vus: 1,
            iterations: 2,
            exec: 'duplicateFileTest',
            startTime: '35s',
        },
    },

    thresholds: {
        http_req_duration: ['p(95)<500'],
        http_req_failed: ['rate<0.01'],
    },
};

const fileData = new SharedArray('file', function () {
    return [open('./test-file.txt')];
});

const URL = 'http://localhost:8080/files';

/* =========================
   1. Асинхронность + нагрузка
   ========================= */
export function asyncPerformanceTest() {
    const payload = {
        file: http.file(fileData[0], 'test-file.txt', 'text/plain'),
    };

    const params = {
        headers: {
            'Client-Id': 'k6-async-client',
            'Idempotency-Key': `async-${__VU}-${__ITER}`,
        },
    };

    const res = http.post(URL, payload, params);

    check(res, {
        'async: status 202': (r) => r.status === 202,
        'async: response < 300ms': (r) => r.timings.duration < 300,
    });

    sleep(1);
}

/* =========================
   2. Идемпотентность по key
   ========================= */
export function idempotencyKeyTest() {
    const payload = {
        file: http.file(fileData[0], 'test-file.txt', 'text/plain'),
    };

    const params = {
        headers: {
            'Client-Id': 'k6-idempotency-client',
            'Idempotency-Key': 'FIXED-IDEMPOTENCY-KEY',
        },
    };

    const res = http.post(URL, payload, params);

    check(res, {
        'idempotency: 202 or already processed': (r) =>
            r.status === 202 || r.json('status') === 'ALREADY_PROCESSED',
    });
}

/* =========================
   3. Дубликат по checksum
   ========================= */
export function duplicateFileTest() {
    const payload = {
        file: http.file(fileData[0], 'test-file.txt', 'text/plain'),
    };

    const params = {
        headers: {
            'Client-Id': 'k6-duplicate-client',
            'Idempotency-Key': `dup-${__ITER}`,
        },
    };

    const res = http.post(URL, payload, params);

    check(res, {
        'duplicate file handled': (r) =>
            r.status === 202 || r.json('status') === 'ALREADY_PROCESSED',
    });
}
