# 卡尔男士中台 · 1200 人容量规划与部署架构（V1）

> 目标：支撑约 **1200 员工**，其中 **400–500 人可能同时在线**（高峰时段全员盯屏/刷数据），并安全承载社媒扫码登录与视频发布。  
> 原则：**单体 Java 水平扩展 + 重任务异步化**，暂不全面微服务化。

---

## 1. 容量假设

### 1.1 两种场景（均保留）

| 维度 | 常规日 | **高峰日（按你反馈）** |
|------|--------|------------------------|
| 注册员工 | 1200 | 1200 |
| 日活 DAU | 600–800 | 800–1000 |
| **同时在线** | 150–250 | **400–500** |
| 在线率 | 12%–20% | **33%–42%** |
| 峰值 API QPS | 80–150 | **250–500**（瞬时可冲 600+） |
| 峰值并发登录 | 30–50/min | **80–120/min**（开班、活动日） |
| 社媒扫码登录并发 | **≤ 8** | Playwright 重，队列 + 限流，与在线人数无关 |
| 视频发布并发 | **≤ 5** | 队列消化，可水平加 worker |
| 租户模型 | 1 总部 + 可选区域子租户 | 沿用芋道多租户 |

### 1.2 QPS 粗算（400–500 在线）

```
假设高峰时每人平均 0.5–1 次 API/秒（列表刷新、切页、表单、大屏）
→ 400 × 0.5 = 200 QPS（ sustained）
→ 500 × 1.0 = 500 QPS（ aggressive）
开班/活动集中打开页面 → 短时尖峰 ×1.5～2
```

**结论（修订）**：

- **400–500 同时在线**：Java 层需要 **3–4 实例**（或 2 台高配各跑 2 进程），不能只用 2 台 4C8G 扛全部 API。
- 瓶颈顺序：**MySQL 连接与慢 SQL** → **Redis 带宽/连接** → **Java CPU**；Playwright 仍独立 worker，不随在线人数线性涨。
- **仍不必微服务化**；需要的是 **更多 App 节点 + DB/缓存升级 + 缓存命中率**。

---

## 2. 推荐服务器规格（生产 · 400–500 同时在线）

### 方案 A：五台主机（**推荐 · 按高峰 500 在线**）

| 节点 | 规格 | 部署组件 | 备注 |
|------|------|----------|------|
| **lb-01** | 2 vCPU · 4 GB | Nginx / OpenResty（SSL、限流、静态） | 可与其他合并，高峰建议独立 |
| **app-01 ~ app-03** | **8 vCPU · 16 GB** · 100 GB SSD ×3 | 每台 `yudao-server` ×1（共 **3 Java 实例**） | 峰值 500 QPS 时 CPU 余量约 40% |
| **app-04**（弹性） | 8 vCPU · 16 GB | 第 4 Java 实例 | 活动日/大屏全员打开时启用 |
| **worker-01** | 8 vCPU · **32 GB** · 300 GB SSD | sau ×3 进程、Playwright | 扫码并发提到 8、发布 5 |
| **worker-02**（可选） | 8 vCPU · 32 GB | 同上 | 发布高峰再加 |
| **data-01** | **8 vCPU · 32 GB** · 1 TB SSD | MySQL 8 **主库** | `max_connections=800` |
| **data-02** | 4 vCPU · 16 GB · 500 GB SSD | MySQL **只读从库**（报表/大屏/list） | 上线即建议有，不仅 Phase 3 |
| **data-03** | 4 vCPU · **8 GB** | Redis 7 **主** + RabbitMQ | Redis `maxmemory 4gb` |
| **data-04**（可选） | 2 vCPU · 4 GB | Redis Sentinel / 从节点 | 高可用 |

**稳态合计**：约 **46 vCPU / 128 GB RAM**（含 1 从库；不含 worker-02、app-04 弹性节点）。  
**对比旧版（80–150 在线）**：App 从 2×4C8G → **3–4×8C16G**，Data 从 4C16G 单库 → **8C32G 主 + 4C16G 从**。

### 方案 A-lite：四台（预算紧，仍按 400 在线设计）

| 节点 | 规格 | 部署 |
|------|------|------|
| **app-01** | 8C16G | Nginx + Vue + Java #1 |
| **app-02** | 8C16G | Java #2 + Java #3（同机两进程，不同端口） |
| **worker-01** | 8C32G | sau ×3 |
| **data-01** | 8C32G | MySQL 主 + Redis + RabbitMQ（**无从库，风险自担**） |

> 400–500 在线可以跑，但 MySQL 与 Java 同机争抢内存，**活动日容易顶满**；正式环境仍推荐方案 A。

### 方案 B：预算紧张（仅试点 <200 在线）

| 节点 | 规格 | 说明 |
|------|------|------|
| **all-in-one** | 8 vCPU · 16 GB | 仅试点，**不可**承载 400+ 同时在线 |

### 对象存储（建议独立）

| 服务 | 用途 |
|------|------|
| OSS / MinIO | 视频、封面、导出；减轻 App 磁盘与带宽 |

---

## 3. 部署拓扑

```mermaid
flowchart TB
  subgraph Internet
    U[员工浏览器 / 1200 人]
  end

  subgraph DMZ
    NG[Nginx 负载均衡<br/>443 / 80]
  end

  subgraph AppLayer[应用层 - 无状态 · 3~4 实例]
    FE[Vue3 静态资源]
    J1[yudao-server #1]
    J2[yudao-server #2]
    J3[yudao-server #3]
    J4[yudao-server #4 弹性]
  end

  subgraph WorkerLayer[重任务层]
    W1[sau_service ×3]
    W2[sau_service 扩容]
    PW[Playwright 池 并发≤8]
  end

  subgraph DataLayer[数据层]
    MY[(MySQL 主库 8C32G)]
    SL[(MySQL 从库 只读)]
    RD[(Redis 4GB+)]
    MQ[(RabbitMQ)]
    OSS[(OSS)]
  end

  U --> NG
  NG --> FE
  NG --> J1
  NG --> J2
  NG --> J3
  NG --> J4
  J1 --> MY
  J2 --> MY
  J3 --> MY
  J1 --> SL
  J2 --> SL
  J3 --> SL
  J1 --> RD
  J2 --> RD
  J3 --> RD
  J1 -->|HTTP 仅投递任务| W1
  J1 --> W2
  MQ --> W1
  MQ --> W2
  W1 --> PW
  W2 --> PW
  W1 --> OSS
  J1 --> OSS
  J2 --> OSS
```

### 流量路径

1. **普通 API**：浏览器 → Nginx → Java（轮询）→ MySQL / Redis  
2. **登录态**：JWT + Redis（必须共享，否则多实例登出/刷新异常）  
3. **扫码登录**：Java 创建任务 → 队列 → sau_worker 执行 → 状态写 Redis → 前端轮询  
4. **视频发布**：Java 落库 PENDING → 队列 → worker 执行 → 回写 SUCCESS/FAILED  

---

## 4. Java 水平扩展设计

### 4.1 无状态要求

| 项目 | 要求 |
|------|------|
| 会话 | Token 存 Redis，禁止 sticky session 依赖单机内存 |
| 文件 | 上传走 OSS，本地只做临时目录 |
| 定时任务 | 仅 **1 个** 实例执行（Quartz 集群或 `@SchedulerLock`） |
| WebSocket | 若启用 IM，需 Redis Pub/Sub 或 MQ 广播 |

### 4.2 Nginx upstream 示例（3–4 后端）

```nginx
upstream yudao_backend {
    least_conn;
    server 10.0.1.11:48080 max_fails=3 fail_timeout=30s;
    server 10.0.1.12:48080 max_fails=3 fail_timeout=30s;
    server 10.0.1.13:48080 max_fails=3 fail_timeout=30s;
    server 10.0.1.14:48080 max_fails=3 fail_timeout=30s backup;
    keepalive 128;
}

limit_req_zone $binary_remote_addr zone=api_limit:20m rate=30r/s;

server {
    listen 443 ssl;
    server_name console.kaer-mens.com;

    location / {
        root /var/www/yudao-ui;
        try_files $uri $uri/ /index.html;
    }

    location /admin-api/ {
        limit_req zone=api_limit burst=80 nodelay;
        proxy_pass http://yudao_backend;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_read_timeout 120s;
        client_max_body_size 512m;
    }
}
```

### 4.3 JVM 建议（每实例 16 GB 机器 · 400–500 在线）

```bash
java -Xms3g -Xmx4g -XX:+UseG1GC -XX:MaxGCPauseMillis=200 \
  -jar yudao-server.jar --spring.profiles.active=prod
```

稳态 **3 实例**，活动日 **4 实例**（或自动扩容）。

---

## 5. Redis 缓存设计

### 5.1 用途划分

| Key 前缀 | 用途 | TTL |
|----------|------|-----|
| `oauth2_access_token:*` | 登录 Token（芋道默认） | 与 token 配置一致 |
| `permission_menu_ids:*` | 菜单权限缓存 | 30 min |
| `user_role_ids:*` | 角色缓存 | 30 min |
| `social:login:session:{id}` | 扫码登录会话 | 10 min |
| `social:publish:job:{id}` | 发布任务状态 | 24 h |
| `ratelimit:login:{userId}` | 登录限流 | 1 min |
| `ratelimit:social:login` | 全局扫码登录槽位 | 实时 |
| `ratelimit:social:publish` | 全局发布槽位 | 实时 |

### 5.2 配置要点

```yaml
spring:
  redis:
    host: 10.0.1.21
    port: 6379
    password: ${REDIS_PASSWORD}
    lettuce:
      pool:
        max-active: 64
        max-idle: 16

yudao:
  cache:
    type: redis
```

### 5.3 内存估算（400–500 在线）

| 项 | 估算 |
|----|------|
| 活跃 Token + 权限缓存 | **1.5–2.5 GB** |
| 登录/发布任务状态 | 200–500 MB |
| 限流计数 + 热点业务缓存 | 500 MB |
| **建议 Redis** | **`maxmemory 4gb`**，预留 6 GB 物理内存 |

连接池：`maxclients 10000`；Java 4 实例 × 64 连接 ≈ 256 并发 Redis 连接，足够。

---

## 6. MySQL 设计

### 6.1 规格（400–500 在线）

| 项 | 建议 |
|----|------|
| 主库 | **8 vCPU · 32 GB** · SSD |
| 从库 | 4 vCPU · 16 GB（**建议上线即有**） |
| 连接数 | `max_connections=800` |
| 写连接 | 4 Java × 80 = **320**（峰值） |
| 读连接 | 报表/大屏/list 走从库，再 **100–150** |

### 6.2 连接池（每 Java 实例）

```yaml
spring:
  datasource:
    dynamic:
      datasource:
        master:
          druid:
            initial-size: 15
            min-idle: 15
            max-active: 80
        slave:   # 只读从库，list/报表/大屏
          druid:
            max-active: 40
```

### 6.3 索引与表（社媒模块扩展）

建议在现有 `social_*` 表上保证：

```sql
-- 发布任务：按门店/状态/时间查询
CREATE INDEX idx_social_publish_tenant_status_time
  ON social_publish_task (tenant_id, status, create_time);

-- 账号：按平台 + 租户
CREATE INDEX idx_social_account_tenant_platform
  ON social_account (tenant_id, platform, deleted);
```

### 6.4 演进

| 阶段 | 动作 |
|------|------|
| V1 | 单主库 + 每日全备 |
| V2 | 主从只读（报表/大屏走从库） |
| V3 | 数据归档（>1 年发布日志） |

---

## 7. 发布 / 登录异步与队列

### 7.1 现状问题

- `sau_service` 使用 **内存 dict** 存 `login_sessions` / `publish_jobs`  
- Java 同步 HTTP 调 worker，易超时、无法限流、worker 重启丢状态  

### 7.2 目标架构

```
前端 → Java API（快速返回 taskId）
         ↓
      MySQL 任务表 + Redis 状态
         ↓
      RabbitMQ（或 Redis Stream）
         ↓
      sau_worker 消费（限并发）
         ↓
      更新 MySQL + Redis，前端轮询 / WebSocket
```

### 7.3 消息队列选型

| 方案 | 适用 |
|------|------|
| **RabbitMQ**（推荐） | 任务可靠、重试、死信队列清晰 |
| Redis Stream | 已上 Redis、任务量不大时可简化 |

**推荐 RabbitMQ**：独立 vhost `kaer-social`，队列：

| 队列 | 说明 | 并发消费者 |
|------|------|------------|
| `social.login.q` | 扫码登录 | 3（全局 sem=**8**） |
| `social.publish.q` | 视频发布 | 3（全局 sem=**5**） |
| `social.login.dlq` | 登录失败死信 | 人工排查 |

### 7.4 Java 侧任务表（示意）

```sql
CREATE TABLE social_async_task (
  id            BIGINT PRIMARY KEY AUTO_INCREMENT,
  tenant_id     BIGINT NOT NULL,
  task_type     VARCHAR(32) NOT NULL COMMENT 'LOGIN/PUBLISH',
  platform      VARCHAR(32),
  account_id    BIGINT,
  payload_json  JSON,
  status        VARCHAR(16) NOT NULL COMMENT 'PENDING/RUNNING/SUCCESS/FAILED',
  progress      INT DEFAULT 0,
  message       VARCHAR(512),
  qrcode_url    TEXT,
  worker_id     VARCHAR(64),
  retry_count   INT DEFAULT 0,
  creator       BIGINT,
  create_time   DATETIME NOT NULL,
  update_time   DATETIME NOT NULL,
  INDEX idx_tenant_status (tenant_id, status, create_time)
);
```

### 7.5 API 行为变更

| 接口 | 现在 | 目标 |
|------|------|------|
| `POST /social/account/login` | 等 worker 完成 | 返回 `{ taskId }`，202 Accepted |
| `GET /social/account/login-status` | 调 sau 内存 | 读 Redis + DB |
| `POST /social/publish/create` | 同步 | 入队，返回 `jobId` |
| `GET /social/publish/get` | 轮询 sau | 读 DB 状态 |

### 7.6 Worker 改造要点

1. 消费 MQ 消息，不再依赖 FastAPI `BackgroundTasks`  
2. `login_sessions` / `publish_jobs` → **Redis Hash**  
3. 进程级 `asyncio.Semaphore(3)` 控制 Playwright 并发  
4. 健康检查：`GET /health` + 当前队列深度  

---

## 8. 限流设计

### 8.1 分层限流

| 层级 | 对象 | 规则 |
|------|------|------|
| Nginx | 单 IP | `30r/s`，burst 80 |
| Gateway/Java | 登录 API | 同一用户 **5 次/min** |
| Java | 扫码登录 | 全局 **8** RUNNING |
| Java | 视频发布 | 全局 **5** RUNNING；单用户 **3 次/小时** |
| sau_worker | Chromium | 每进程 Semaphore 2–3，worker 开 3 进程 |

### 8.2 Redis 限流伪代码（Java）

```java
// 全局扫码登录槽位
String key = "ratelimit:social:login:running";
Long running = redis.incr(key);
if (running > 8) {
    redis.decr(key);
    throw new ServiceException("当前扫码登录人数较多，请稍后再试");
}
try {
    enqueueLoginTask(...);
} finally {
    // 任务结束回调里 decr
}
```

### 8.3 前端体验

- 超限时返回 **429**，文案：「当前登录排队较多，前面还有 N 人」  
- 发布任务展示 **队列位置 + 预计等待**

---

## 9. 监控与运维

| 项 | 工具建议 |
|----|----------|
| 指标 | Prometheus + Grafana（JVM、MySQL、Redis、MQ 队列深度） |
| 日志 | ELK 或 Loki；Java + sau 统一 JSON 格式 |
| 告警 | API 5xx、MySQL 连接耗尽、MQ 堆积 >100、磁盘 >80% |
| 备份 | MySQL 全备每日 + binlog；Redis RDB 每小时 |

---

## 10. 实施路线图

### Phase 0（当前 · 试点）

- [x] 单体 Java + 单 sau_service  
- [ ] 生产环境变量与 `conf.py` 分离  
- [ ] HTTPS + Nginx 反代  

### Phase 1（1200 人 · **按 400–500 在线** 上线）

- [ ] **方案 A** 或 A-lite 四套机到位  
- [ ] Java **3 实例** + Nginx + 第 4 实例弹性预案  
- [ ] MySQL **8C32G 主 + 从库**，读写分离配好  
- [ ] Redis **4GB** 独立  
- [ ] OSS + CDN 静态资源（减轻 Nginx）  
- [ ] 压测目标：**500 并发虚拟用户，P95 < 800ms，错误率 < 0.1%**（脚本见 [LOAD-TEST.md](./LOAD-TEST.md)）

### Phase 2（上线后 1–2 月）

- [ ] 引入 **RabbitMQ** + `social_async_task` 表  
- [ ] Java 登录/发布改 **异步 API**  
- [ ] sau_worker 改 MQ 消费 + Redis 状态  
- [ ] 全局限流（登录 **8** / 发布 **5**）  
- [ ] worker 可水平加 **worker-02**  

### Phase 3（按需）

- [ ] MySQL 只读从库（大屏/报表）  
- [ ] 发布任务调度（定时发布、批量门店）  
- [ ] 考虑 K8s（仅当节点 >6 或发布频繁变更时）  

---

## 11. 配置清单速查

| 组件 | 地址（示例） | 端口 |
|------|--------------|------|
| Nginx | 10.0.1.10 | 443 |
| yudao-server #1 | 10.0.1.11 | 48080 |
| yudao-server #2 | 10.0.1.12 | 48080 |
| sau_service #1 | 10.0.1.13 | 5410 |
| sau_service #2 | 10.0.1.13 | 5411 |
| MySQL | 10.0.1.21 | 3306 |
| Redis | 10.0.1.21 | 6379 |
| RabbitMQ | 10.0.1.21 | 5672 |
| 总部大屏 | 外链 `/social/headquarters` | 443 |

```yaml
# application-prod.yaml 片段
yudao:
  social:
    sau:
      base-url: http://10.0.1.13:5410
      mode: async          # Phase 2：async | sync
      login-max-running: 5
      publish-max-running: 3
  mq:
    type: rabbitmq
    social-login-queue: social.login.q
    social-publish-queue: social.publish.q
```

---

## 12. 总结

| 问题 | 结论 |
|------|------|
| 400–500 同时在线要不要微服务？ | **仍不要**；要 **3–4 Java + 主从 MySQL + 4G Redis** |
| 与 80–150 在线差在哪？ | 机器规格 **约 2–3 倍**，**从库提前上**，Java **+1～2 实例** |
| 最大风险？ | **MySQL 写库 + 慢 SQL**；其次 Redis；Playwright 仍队列隔离 |
| 压测必做？ | **是** — k6 脚本见 [docs/loadtest/](./loadtest/) + [LOAD-TEST.md](./LOAD-TEST.md) |

本设计为 **V1 可落地版本**；Phase 2 队列与限流可在现有 `yudao-module-social` + `sau_service` 上增量改造，无需重写业务。
