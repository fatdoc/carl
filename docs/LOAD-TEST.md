# 卡尔男士中台 · 压测方案与通过标准

> 对应架构文档：[ARCHITECTURE-1200.md](./ARCHITECTURE-1200.md)  
> 目标：在 **400–500 同时在线** 场景下，验证 Java + MySQL + Redis 能否达标，再决定最终机器台数。

---

## 1. 压测范围

### 1.1 纳入压测（HTTP API）

| 接口 | 方法 | 场景权重 | 说明 |
|------|------|----------|------|
| `/admin-api/system/auth/login` | POST | 尖峰 100% / 稳态每轮 1 次 | 开班集中登录 |
| `/admin-api/system/auth/get-permission-info` | GET | **35%** | 进后台、刷新菜单 |
| `/admin-api/social/account/page` | GET | **25%** | 账号列表 |
| `/admin-api/social/screen/dashboard` | GET | **25%** | 总部大屏轮询 |
| `/admin-api/social/publish/page` | GET | **10%** | 发布任务列表 |
| `/admin-api/social/account/list-all-simple` | GET | **5%** | 下拉选账号 |

### 1.2 不纳入常规压测（单独限流验证）

| 接口 | 原因 |
|------|------|
| `/admin-api/social/account/login` | 触发 Playwright，**全局 ≤ 8 并发** |
| `/admin-api/social/account/check` | 调 sau_service，慢且重 |
| `/admin-api/social/publish/create` | 视频发布队列，**全局 ≤ 5 并发** |

社媒扫码/发布用 **功能测试 + 队列限流单测**，不要用 500 VU 去打。

---

## 2. 通过标准（Phase 1 上线门槛）

### 2.1 稳态浏览（k6-peak-browse.js · 500 VU · 10 分钟）

| 指标 | 通过线 | 说明 |
|------|--------|------|
| 错误率 `http_req_failed` | **< 0.1%** | 非 2xx/超时 |
| 业务失败率 `code != 0` | **< 0.1%** | 脚本内 check |
| P95 延迟 · 权限接口 | **< 800 ms** | get-permission-info |
| P95 延迟 · 列表接口 | **< 800 ms** | account/page、publish/page |
| P95 延迟 · 大屏接口 | **< 1000 ms** | screen/dashboard |
| P99 延迟 · 全接口 | **< 2000 ms** | 允许少量长尾 |
| Java 堆内存 | 无 OOM，GC 后 < 75% | 每实例 |
| MySQL 活跃连接 | < `max_connections` 的 **70%** | 主库 |
| Redis 内存 | < `maxmemory` 的 **80%** | — |
| CPU · App 节点 |  sustained < **75%** | 3 台 8C16G |

### 2.2 尖峰打开（k6-spike-open.js · 500 VU · 2 分钟爬坡）

| 指标 | 通过线 |
|------|--------|
| 错误率 | **< 0.5%**（尖峰可略放宽） |
| 登录 P95 | **< 1500 ms** |
| 权限 + 大屏 P95 | **< 1500 ms** |
| 无 502/503 | Nginx 不熔断 |

### 2.3 不通过时的排查顺序

1. **MySQL 慢 SQL** → `SHOW PROCESSLIST`、慢查询日志  
2. **连接池耗尽** → Hikari `maximum-pool-size`、实例数  
3. **Redis 热点 key** → 权限/菜单缓存是否命中  
4. **Java CPU** → 加实例或调线程池  
5. **Nginx worker / 上游超时** → `proxy_read_timeout`

---

## 3. 环境准备

### 3.1 安装 k6

```bash
# macOS
brew install k6

# 或 Docker
docker run --rm -i grafana/k6 run - < docs/loadtest/k6-smoke.js
```

### 3.2 压测专用配置

**必须**在压测环境关闭验证码，否则 login 无法自动化：

```yaml
# application-prod.yaml 或 application-stress.yaml
yudao:
  captcha:
    enable: false   # 仅压测环境；生产上线前改回 true
```

建议单独 `stress` profile，不要直接在产线关验证码。

### 3.3 种子用户

```bash
mysql -u root -p ruoyi-vue-pro < docs/loadtest/seed-test-users.sql
```

生成 `loadtest001` ~ `loadtest500`，密码 `admin123`，绑定超级管理员角色。

### 3.4 环境变量

| 变量 | 默认 | 说明 |
|------|------|------|
| `BASE_URL` | `http://127.0.0.1:48080` | Java 网关或直连 |
| `API_PREFIX` | `/admin-api` | 与 Nginx 一致 |
| `TENANT_ID` | `1` | 租户 ID |
| `PASSWORD` | `admin123` | 压测账号密码 |
| `VUS` | `500` | 虚拟用户数 |
| `DURATION` | `10m` | 稳态时长 |

---

## 4. 执行步骤

### Step 0：冒烟（1 分钟）

```bash
cd /path/to/卡尔男士中控台
k6 run docs/loadtest/k6-smoke.js
```

### Step 1：尖峰打开

```bash
k6 run \
  -e BASE_URL=http://10.0.1.10 \
  -e VUS=500 \
  docs/loadtest/k6-spike-open.js
```

### Step 2：稳态浏览（主验收）

```bash
k6 run \
  -e BASE_URL=http://10.0.1.10 \
  -e VUS=500 \
  -e DURATION=10m \
  docs/loadtest/k6-peak-browse.js
```

### Step 3：输出报告

```bash
k6 run --out json=docs/loadtest/results/peak-$(date +%Y%m%d).json \
  -e BASE_URL=http://10.0.1.10 \
  docs/loadtest/k6-peak-browse.js
```

---

## 5. 监控盯盘清单

压测期间同步观察（Grafana / 云监控）：

| 组件 | 盯什么 | 告警线 |
|------|--------|--------|
| **Nginx** | QPS、499/502/504 | 502 > 0 持续 1min |
| **Java** | JVM Heap、GC、Tomcat 线程 | Full GC > 1/min |
| **MySQL 主** | QPS、慢查询、Threads_connected | 连接 > 560（800×70%） |
| **MySQL 从** | 复制延迟 | > 5s |
| **Redis** | used_memory、connected_clients | 内存 > 80% |
| **sau_service** | 不应被常规压测触发 | CPU 应接近 idle |

---

## 6. 场景与脚本对照

| 业务场景 | 脚本 | VU | 时长 |
|----------|------|-----|------|
| 日常 400 人在线刷后台 | `k6-peak-browse.js` | 500 | 10m 稳态 |
| 开班全员同时打开 | `k6-spike-open.js` | 500 | 2m 爬坡 |
| CI / 环境自检 | `k6-smoke.js` | 10 | 1m |

---

## 7. 压测结论怎么用

| 结果 | 动作 |
|------|------|
| 500 VU 全绿，App CPU < 50% | 方案 A 可 **3 台 Java** 稳态，第 4 台仅活动日弹性 |
| 500 VU 全绿，App CPU 60–75% | 维持 3 台，**提前准备第 4 台** |
| MySQL 连接/慢 SQL 先爆 | 加从库、优化 SQL、调连接池，**不必先加 Java** |
| 尖峰登录 P95 > 1.5s | 检查 Redis 会话、登录日志异步、Nginx 上游数 |
| 任一节点 OOM | 加内存或减 `-Xmx`，查泄漏 |

压测通过后，回到 [ARCHITECTURE-1200.md §10 Phase 1](./ARCHITECTURE-1200.md) 勾选上线清单。
