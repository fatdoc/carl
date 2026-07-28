/**
 * 尖峰压测：模拟开班/活动日「全员同时打开后台」
 *
 * 2 分钟内从 0 冲到 500 VU，每人只做一次登录 + 权限拉取 + 大屏
 *
 * k6 run docs/loadtest/k6-spike-open.js
 */
import { check } from 'k6';
import http from 'k6/http';
import { sleep } from 'k6';
import {
  apiUrl,
  assertApiOk,
  defaultHeaders,
  loadtestUsername,
  login,
} from './lib/common.js';

const SPIKE_VUS = Number(__ENV.VUS || 500);

export const options = {
  scenarios: {
    spike_open: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '2m', target: SPIKE_VUS },
        { duration: '3m', target: SPIKE_VUS },
        { duration: '30s', target: 0 },
      ],
      gracefulRampDown: '20s',
    },
  },
  thresholds: {
    http_req_failed: ['rate<0.005'],
    'http_req_duration{name:POST /system/auth/login}': ['p(95)<1500'],
    'http_req_duration{name:GET /system/auth/get-permission-info}': ['p(95)<1200'],
    'http_req_duration{name:GET /social/screen/dashboard}': ['p(95)<1500'],
  },
};

export default function () {
  const token = login(loadtestUsername(__VU));
  const headers = { headers: defaultHeaders(token) };

  const permission = http.get(
    apiUrl('/system/auth/get-permission-info'),
    { ...headers, tags: { name: 'GET /system/auth/get-permission-info' } },
  );
  assertApiOk(permission, 'permission');

  const dashboard = http.get(
    apiUrl('/social/screen/dashboard?region=全国'),
    { ...headers, tags: { name: 'GET /social/screen/dashboard' } },
  );
  assertApiOk(dashboard, 'screen-dashboard');

  check(dashboard, {
    'dashboard has data': (r) => r.json('data') !== null,
  });

  sleep(Math.random() * 3 + 1);
}
