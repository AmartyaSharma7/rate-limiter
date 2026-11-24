// k6 load test for POST /v1/check
// Install k6 (macOS):  brew install k6
// Run:                 k6 run load-test/check.js
// Read the summary: http_req_duration p(95) and p(99) are the numbers for your README.
import http from 'k6/http';
import { check } from 'k6';

export const options = { vus: 50, duration: '60s' };

export default function () {
  const body = JSON.stringify({ tenantId: `t${__VU % 10}`, resource: 'orders', cost: 1 });
  const res = http.post('http://localhost:8080/v1/check', body, {
    headers: { 'Content-Type': 'application/json' },
  });
  check(res, { 'is 200': (r) => r.status === 200 });
}
