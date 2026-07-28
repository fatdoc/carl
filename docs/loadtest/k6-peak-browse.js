/**
 * 稳态浏览压测：模拟 400–500 人同时在线刷页面
 *
 * 前置：mysql < docs/loadtest/seed-test-users.sql
 * 压测环境须关闭验证码：yudao.captcha.enable=false
 *
 * k6 run docs/loadtest/k6-peak-browse.js
 * k6 run -e VUS=500 -e DURATION=10m docs/loadtest/k6-peak-browse.js
 */
import { sleep } from 'k6';
import {
  browseOnce,
  defaultThresholds,
  loadtestUsername,
  login,
} from './lib/common.js';

const VUS = Number(__ENV.VUS || 500);
const DURATION = __ENV.DURATION || '10m';

export const options = {
  scenarios: {
    peak_browse: {
      executor: 'ramping-vus',
      startVUs: 0,
      stages: [
        { duration: '3m', target: VUS },   // 3 分钟爬坡到目标在线
        { duration: DURATION, target: VUS }, // 稳态保持
        { duration: '1m', target: 0 },       // 缓降
      ],
      gracefulRampDown: '30s',
    },
  },
  thresholds: defaultThresholds,
};

export function setup() {
  // 预热：确认首个账号可登录
  login(loadtestUsername(1));
  return {};
}

export default function () {
  const username = loadtestUsername(__VU);
  const token = login(username);
  browseOnce(token);
  // 模拟用户平均 2–4 秒一次操作（0.5–1 QPS/人）
  sleep(Math.random() * 2 + 2);
}
