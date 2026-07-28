-- 压测专用账号：loadtest001 ~ loadtest500
-- 密码统一为 admin123（与默认 admin 相同 bcrypt）
-- 执行前请确认 id 区间不与现有用户冲突，可按需调整 @start_id

SET @start_id = 10001;
SET @count = 500;
SET @pwd = '$2a$04$.vd8nPeLwxt6hnSzmAoAyul8BOLX7Cib6QhcxRe30rfvrIPQHH1OG';
SET @tenant_id = 1;
SET @role_id = 1; -- 超级管理员，含 social 全部权限

-- 关闭安全模式以便批量 INSERT（MySQL 客户端）
SET SESSION sql_safe_updates = 0;

-- 清理旧压测账号（可选，重复执行时使用）
DELETE FROM system_user_role WHERE user_id >= @start_id AND user_id < @start_id + @count;
DELETE FROM system_users WHERE id >= @start_id AND id < @start_id + @count AND username LIKE 'loadtest%';

-- 批量创建用户（MySQL 8+ 支持 recursive CTE）
INSERT INTO system_users (
  id, username, password, nickname, remark, dept_id, post_ids,
  email, mobile, sex, avatar, status, login_ip, login_date,
  creator, create_time, updater, update_time, deleted, tenant_id
)
WITH RECURSIVE seq AS (
  SELECT 1 AS n
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < @count
)
SELECT
  @start_id + n - 1,
  CONCAT('loadtest', LPAD(n, 3, '0')),
  @pwd,
  CONCAT('压测用户', LPAD(n, 3, '0')),
  'loadtest auto seed',
  103,
  '[1]',
  CONCAT('loadtest', LPAD(n, 3, '0'), '@test.local'),
  CONCAT('1380000', LPAD(n, 4, '0')),
  1,
  NULL,
  0,
  '',
  NULL,
  '1',
  NOW(),
  '1',
  NOW(),
  b'0',
  @tenant_id
FROM seq;

-- 绑定超级管理员角色
INSERT INTO system_user_role (user_id, role_id, creator, create_time, updater, update_time, deleted, tenant_id)
WITH RECURSIVE seq AS (
  SELECT 1 AS n
  UNION ALL
  SELECT n + 1 FROM seq WHERE n < @count
)
SELECT
  @start_id + n - 1,
  @role_id,
  '1',
  NOW(),
  '1',
  NOW(),
  b'0',
  @tenant_id
FROM seq;

SELECT COUNT(*) AS seeded_users FROM system_users WHERE username LIKE 'loadtest%';
