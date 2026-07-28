# 卡尔男士 · 连锁门店中台融合说明

本项目为 **卡尔男士** 男士理发连锁品牌打造私有化部署 AI 连锁门店中台，基于 ruoyi-vue-pro（SaaS 基座）与 social-auto-upload（社交媒体一键发布）融合构建。

## 架构

```
┌─────────────────────┐     REST API      ┌──────────────────────────┐
│  yudao-ui-admin     │ ────────────────► │  ruoyi-vue-pro (Java)    │
│  (Vue3 管理后台)     │                   │  yudao-module-social     │
└─────────────────────┘                   └────────────┬─────────────┘
                                                       │ HTTP
                                                       ▼
                                            ┌──────────────────────────┐
                                            │  sau_service (Python)    │
                                            │  social-auto-upload      │
                                            │  Playwright 浏览器自动化   │
                                            └──────────────────────────┘
```

## 功能

- **社媒账号管理**：在 SaaS 后台添加抖音/快手/小红书/B站/视频号/YouTube 账号
- **扫码登录**：通过浏览器自动化完成平台 Cookie 认证
- **一键发布**：上传视频并发布到已绑定的社交媒体账号

## 启动步骤

### 1. 数据库

```bash
mysql -u root -p ruoyi-vue-pro-jdk8 < ruoyi-vue-pro/sql/mysql/social.sql
```

### 2. Python 发布服务

```bash
cd social-auto-upload
cp conf.example.py conf.py   # 如已存在可跳过
uv pip install -e ".[service]"
uv run patchright install chromium
python -m sau_service.main
```

服务默认监听 `http://127.0.0.1:5410`

### 3. Java 后端

```bash
cd ruoyi-vue-pro
mvn clean package -DskipTests -pl yudao-server -am
java -jar yudao-server/target/yudao-server.jar
```

配置项（`application.yaml`）：

```yaml
yudao:
  social:
    sau:
      base-url: http://127.0.0.1:5410
      video-base-path: /path/to/social-auto-upload/videoFile
```

### 4. Vue 前端

```bash
cd yudao-ui-admin-vue3
pnpm install
pnpm dev
```

登录后台后，在左侧菜单 **营销推广** 中操作。

## 目录说明

| 目录 | 说明 |
|------|------|
| `ruoyi-vue-pro/yudao-module-social/` | Java 社媒业务模块 |
| `social-auto-upload/sau_service/` | Python HTTP 服务封装 |
| `yudao-ui-admin-vue3/src/views/social/` | 前端页面 |
| `ruoyi-vue-pro/sql/mysql/social.sql` | 数据库表与菜单 |

## 注意事项

1. 扫码登录需要服务器能启动 Chromium（建议有图形界面或 Xvfb）
2. Cookie 以 JSON 文件存储在 `social-auto-upload/cookies/` 目录
3. 多租户通过 `tenantId_账号名` 隔离 Cookie
4. B站/YouTube 发布建议通过 CLI 完成，HTTP 接口暂未完全接入
