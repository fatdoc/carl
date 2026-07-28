import { check, fail } from 'k6';
import http from 'k6/http';

export const BASE_URL = __ENV.BASE_URL || 'http://127.0.0.1:48080';
export const API_PREFIX = __ENV.API_PREFIX || '/admin-api';
export const TENANT_ID = __ENV.TENANT_ID || '1';
export const PASSWORD = __ENV.PASSWORD || 'admin123';

export function apiUrl(path) {
  return `${BASE_URL}${API_PREFIX}${path}`;
}

export function defaultHeaders(token) {
  const headers = {
    'Content-Type': 'application/json',
    'tenant-id': TENANT_ID,
  };
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }
  return headers;
}

export function login(username) {
  const res = http.post(
    apiUrl('/system/auth/login'),
    JSON.stringify({ username, password: PASSWORD }),
    { headers: defaultHeaders(), tags: { name: 'POST /system/auth/login' } },
  );

  const ok = check(res, {
    'login status 200': (r) => r.status === 200,
    'login code 0': (r) => r.json('code') === 0,
    'login has token': (r) => !!r.json('data.accessToken'),
  });

  if (!ok) {
    fail(`login failed for ${username}: ${res.status} ${res.body}`);
  }

  return res.json('data.accessToken');
}

export function loadtestUsername(vu) {
  return `loadtest${String(vu).padStart(3, '0')}`;
}

export function assertApiOk(res, name) {
  return check(res, {
    [`${name} status 200`]: (r) => r.status === 200,
    [`${name} code 0`]: (r) => r.json('code') === 0,
  });
}

export function browseOnce(token) {
  const headers = { headers: defaultHeaders(token) };
  const results = {};

  results.permission = http.get(
    apiUrl('/system/auth/get-permission-info'),
    { ...headers, tags: { name: 'GET /system/auth/get-permission-info' } },
  );
  assertApiOk(results.permission, 'permission');

  results.accountPage = http.get(
    apiUrl('/social/account/page?pageNo=1&pageSize=10'),
    { ...headers, tags: { name: 'GET /social/account/page' } },
  );
  assertApiOk(results.accountPage, 'account-page');

  results.dashboard = http.get(
    apiUrl('/social/screen/dashboard?region=全国'),
    { ...headers, tags: { name: 'GET /social/screen/dashboard' } },
  );
  assertApiOk(results.dashboard, 'screen-dashboard');

  results.publishPage = http.get(
    apiUrl('/social/publish/page?pageNo=1&pageSize=10'),
    { ...headers, tags: { name: 'GET /social/publish/page' } },
  );
  assertApiOk(results.publishPage, 'publish-page');

  results.accountList = http.get(
    apiUrl('/social/account/list-all-simple'),
    { ...headers, tags: { name: 'GET /social/account/list-all-simple' } },
  );
  assertApiOk(results.accountList, 'account-list');

  return results;
}

export const defaultThresholds = {
  http_req_failed: ['rate<0.001'],
  'http_req_duration{name:GET /system/auth/get-permission-info}': ['p(95)<800'],
  'http_req_duration{name:GET /social/account/page}': ['p(95)<800'],
  'http_req_duration{name:GET /social/screen/dashboard}': ['p(95)<1000'],
  'http_req_duration{name:GET /social/publish/page}': ['p(95)<800'],
  'http_req_duration{name:GET /social/account/list-all-simple}': ['p(95)<600'],
};
