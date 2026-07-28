/**
 * 冒烟压测：10 并发，验证脚本与环境可用
 *
 * k6 run docs/loadtest/k6-smoke.js
 */
import { sleep } from 'k6';
import { browseOnce, login } from './lib/common.js';

export const options = {
  vus: 10,
  duration: '1m',
  thresholds: {
    http_req_failed: ['rate<0.01'],
    http_req_duration: ['p(95)<2000'],
  },
};

export function setup() {
  return { token: login(__ENV.USERNAME || 'admin') };
}

export default function (data) {
  browseOnce(data.token);
  sleep(1);
}
