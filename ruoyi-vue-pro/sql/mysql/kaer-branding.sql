-- 卡尔男士品牌文案初始化/更新
UPDATE `system_tenant` SET `name` = '卡尔男士', `contact_name` = '卡尔男士总部' WHERE `id` = 1;
UPDATE `system_users` SET `nickname` = '卡尔总部', `remark` = '卡尔男士连锁中台管理员' WHERE `id` = 1;
UPDATE `system_dept` SET `name` = '卡尔男士总部' WHERE `id` = 100;
UPDATE `system_oauth2_client` SET `name` = '卡尔男士', `description` = '卡尔男士连锁门店中台' WHERE `id` = 1;

UPDATE `system_menu` SET `name` = '营销推广' WHERE `id` = 30000;
UPDATE `system_menu` SET `name` = '平台账号' WHERE `id` = 30001;
UPDATE `system_menu` SET `name` = '内容发布' WHERE `id` = 30002;

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (30003, '总部大屏', 'social:screen:query', 2, 0, 30000, 'http://localhost:80/social/headquarters', 'ep:data-analysis', NULL, NULL, 0, b'1', b'0', b'1', 'admin', NOW(), 'admin', NOW(), b'0')
ON DUPLICATE KEY UPDATE `name`='总部大屏', `path`='http://localhost:80/social/headquarters', `component`=NULL, `component_name`=NULL, `permission`='social:screen:query';

INSERT INTO `system_menu` (`id`, `name`, `permission`, `type`, `sort`, `parent_id`, `path`, `icon`, `component`, `component_name`, `status`, `visible`, `keep_alive`, `always_show`, `creator`, `create_time`, `updater`, `update_time`, `deleted`)
VALUES (30031, '大屏查询', 'social:screen:query', 3, 1, 30003, '', '', '', NULL, 0, b'1', b'1', b'1', 'admin', NOW(), 'admin', NOW(), b'0')
ON DUPLICATE KEY UPDATE `permission`='social:screen:query';
