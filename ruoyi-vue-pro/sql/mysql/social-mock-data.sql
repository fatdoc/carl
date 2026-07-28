-- 卡尔男士 - 营销推广模拟数据
-- 用途：平台账号、内容发布页面联调
-- 前置：先执行 ruoyi-vue-pro/sql/mysql/social.sql 创建表结构与菜单

SET NAMES utf8mb4;
SET @tenant_id := 1;

START TRANSACTION;

-- 可重复执行：先清理本脚本创建的模拟账号与发布任务
DELETE FROM `social_publish_task`
WHERE `tenant_id` = @tenant_id
  AND `account_key` IN (
    '1_kaer_hq_douyin',
    '1_kaer_hq_xhs',
    '1_kaer_hq_tencent',
    '1_kaer_zz_east_douyin',
    '1_kaer_erqi_kuaishou',
    '1_kaer_university_bilibili',
    '1_kaer_training_youtube'
  );

DELETE FROM `social_account`
WHERE `tenant_id` = @tenant_id
  AND `account_key` IN (
    '1_kaer_hq_douyin',
    '1_kaer_hq_xhs',
    '1_kaer_hq_tencent',
    '1_kaer_zz_east_douyin',
    '1_kaer_erqi_kuaishou',
    '1_kaer_university_bilibili',
    '1_kaer_training_youtube'
  );

INSERT INTO `social_account`
(`name`, `platform`, `account_key`, `status`, `cookie_path`, `remark`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
VALUES
('卡尔男士总部抖音号', 'douyin', '1_kaer_hq_douyin', 1, 'cookies/douyin_1_kaer_hq_douyin.json', '总部品牌号，承接品牌曝光、团购转化与同城投放。', 'admin', DATE_SUB(NOW(), INTERVAL 38 DAY), 'admin', NOW(), b'0', @tenant_id),
('卡尔男士总部小红书', 'xiaohongshu', '1_kaer_hq_xhs', 1, 'cookies/xiaohongshu_1_kaer_hq_xhs.json', '用于发型案例、探店笔记、护理知识种草。', 'admin', DATE_SUB(NOW(), INTERVAL 35 DAY), 'admin', NOW(), b'0', @tenant_id),
('卡尔男士视频号', 'tencent', '1_kaer_hq_tencent', 2, 'cookies/tencent_1_kaer_hq_tencent.json', '企业微信生态内容号，待重新扫码确认。', 'admin', DATE_SUB(NOW(), INTERVAL 31 DAY), 'admin', NOW(), b'0', @tenant_id),
('郑州东区店抖音', 'douyin', '1_kaer_zz_east_douyin', 1, 'cookies/douyin_1_kaer_zz_east_douyin.json', '门店本地号，主打同城短视频和客户前后对比。', 'admin', DATE_SUB(NOW(), INTERVAL 24 DAY), 'admin', NOW(), b'0', @tenant_id),
('二七万达店快手', 'kuaishou', '1_kaer_erqi_kuaishou', 0, 'cookies/kuaishou_1_kaer_erqi_kuaishou.json', '门店更换设备后 Cookie 失效，需要重新登录。', 'admin', DATE_SUB(NOW(), INTERVAL 21 DAY), 'admin', NOW(), b'0', @tenant_id),
('大学路店B站', 'bilibili', '1_kaer_university_bilibili', 2, 'cookies/bilibili_1_kaer_university_bilibili.json', '用于发型教程、店内培训和长视频素材沉淀。', 'admin', DATE_SUB(NOW(), INTERVAL 18 DAY), 'admin', NOW(), b'0', @tenant_id),
('卡尔培训YouTube', 'youtube', '1_kaer_training_youtube', 2, 'cookies/youtube_1_kaer_training_youtube.json', '海外素材同步与培训内容备份，HTTP 发布暂不完全接入。', 'admin', DATE_SUB(NOW(), INTERVAL 16 DAY), 'admin', NOW(), b'0', @tenant_id);

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '夏季清爽短发改造｜郑州东区店',
       '门店真实顾客改造案例，突出清爽、好打理、适合通勤。',
       '男士理发,清爽短发,郑州同城,卡尔男士',
       'https://static.kaer-demo.local/social/videos/zz-east-summer-short.mp4',
       '/data/social-upload-videos/zz-east-summer-short.mp4',
       NULL, 2, 'mock-job-douyin-20260701-001', NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 7 DAY), 'admin', DATE_SUB(NOW(), INTERVAL 7 DAY), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_zz_east_douyin';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '男士通勤发型三步打理',
       '总部号标准化内容，展示洗剪吹后日常打理步骤。',
       '通勤发型,男士护理,发型教程,卡尔男士',
       'https://static.kaer-demo.local/social/videos/hq-commute-style.mp4',
       '/data/social-upload-videos/hq-commute-style.mp4',
       NULL, 2, 'mock-job-douyin-20260702-002', NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 6 DAY), 'admin', DATE_SUB(NOW(), INTERVAL 6 DAY), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_hq_douyin';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '小红书探店笔记：第一次来卡尔男士怎么选发型',
       '以新客视角介绍门店服务流程、发型沟通和护理建议。',
       '男士理发,探店,小红书种草,发型沟通',
       'https://static.kaer-demo.local/social/videos/xhs-first-visit.mp4',
       '/data/social-upload-videos/xhs-first-visit.mp4',
       NULL, 2, 'mock-job-xhs-20260703-003', NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 5 DAY), 'admin', DATE_SUB(NOW(), INTERVAL 5 DAY), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_hq_xhs';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '暑期学生剪发福利',
       '面向大学路周边学生群体的暑期活动预告。',
       '学生剪发,暑期福利,男士发型,大学路',
       'https://static.kaer-demo.local/social/videos/student-summer-offer.mp4',
       '/data/social-upload-videos/student-summer-offer.mp4',
       DATE_ADD(NOW(), INTERVAL 2 DAY), 0, NULL, NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 2 DAY), 'admin', DATE_SUB(NOW(), INTERVAL 2 DAY), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_hq_douyin';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '门店店长手艺展示：纹理烫前后对比',
       '展示店长技术能力，突出自然蓬松和易打理效果。',
       '纹理烫,前后对比,门店案例,男士烫发',
       'https://static.kaer-demo.local/social/videos/texture-perm-before-after.mp4',
       '/data/social-upload-videos/texture-perm-before-after.mp4',
       NULL, 1, 'mock-job-douyin-20260707-004', NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 18 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 18 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_zz_east_douyin';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '老客复购卡权益说明',
       '解释会员储值、护理券、剪发权益和预约方式。',
       '会员权益,复购卡,男士护理,卡尔会员',
       'https://static.kaer-demo.local/social/videos/member-card-benefits.mp4',
       '/data/social-upload-videos/member-card-benefits.mp4',
       DATE_ADD(NOW(), INTERVAL 5 HOUR), 0, NULL, NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 12 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 12 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_hq_xhs';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '视频号直播预告：夏季发型答疑',
       '预告总部直播，邀请门店发型师回答夏季发型和护理问题。',
       '视频号直播,发型答疑,男士护理,卡尔男士',
       'https://static.kaer-demo.local/social/videos/tencent-live-preview.mp4',
       '/data/social-upload-videos/tencent-live-preview.mp4',
       DATE_ADD(NOW(), INTERVAL 1 DAY), 0, NULL, NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 10 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 10 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_hq_tencent';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '二七万达店快手同城活动',
       '快手同城活动素材，发布前账号状态校验失败。',
       '快手同城,门店活动,男士理发,二七万达',
       'https://static.kaer-demo.local/social/videos/erqi-kuaishou-local.mp4',
       '/data/social-upload-videos/erqi-kuaishou-local.mp4',
       NULL, 3, 'mock-job-kuaishou-20260708-005', '账号 Cookie 已过期，请重新扫码登录后再发布。',
       'admin', DATE_SUB(NOW(), INTERVAL 8 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 8 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_erqi_kuaishou';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       'B站门店培训花絮：标准洗剪吹流程',
       '内部培训素材二次剪辑，用于长视频平台沉淀。',
       '门店培训,洗剪吹,理发流程,B站',
       'https://static.kaer-demo.local/social/videos/bilibili-training-cut.mp4',
       '/data/social-upload-videos/bilibili-training-cut.mp4',
       NULL, 3, NULL, 'B站发布建议通过 CLI 完成，HTTP 接口暂未完全接入。',
       'admin', DATE_SUB(NOW(), INTERVAL 6 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 6 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_university_bilibili';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '海外素材同步：Men Haircut Service Clip',
       '总部培训内容英文素材备份，供后续海外渠道测试。',
       'men haircut,barber training,kaer men,store operation',
       'https://static.kaer-demo.local/social/videos/youtube-training-sync.mp4',
       '/data/social-upload-videos/youtube-training-sync.mp4',
       NULL, 3, NULL, 'YouTube cookie 缺失或过期，请先完成本地浏览器登录。',
       'admin', DATE_SUB(NOW(), INTERVAL 4 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 4 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_training_youtube';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '雨天男士发型护理提醒',
       '雨季门店运营内容，提醒顾客保持头皮清爽并预约护理。',
       '雨天护理,头皮护理,男士发型,门店预约',
       'https://static.kaer-demo.local/social/videos/rainy-day-care.mp4',
       '/data/social-upload-videos/rainy-day-care.mp4',
       NULL, 1, 'mock-job-xhs-20260709-006', NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 2 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 2 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_hq_xhs';

INSERT INTO `social_publish_task`
(`account_id`, `platform`, `account_key`, `title`, `description`, `tags`, `file_url`, `file_path`, `schedule_time`, `status`, `external_job_id`, `error_msg`, `creator`, `create_time`, `updater`, `update_time`, `deleted`, `tenant_id`)
SELECT `id`, `platform`, `account_key`,
       '周末预约提醒：提前锁定发型师',
       '总部号周末预约提醒，导向小程序或门店电话咨询。',
       '周末预约,发型师预约,男士理发,同城生活',
       'https://static.kaer-demo.local/social/videos/weekend-booking-reminder.mp4',
       '/data/social-upload-videos/weekend-booking-reminder.mp4',
       DATE_ADD(NOW(), INTERVAL 18 HOUR), 0, NULL, NULL,
       'admin', DATE_SUB(NOW(), INTERVAL 1 HOUR), 'admin', DATE_SUB(NOW(), INTERVAL 1 HOUR), b'0', @tenant_id
FROM `social_account`
WHERE `tenant_id` = @tenant_id AND `deleted` = b'0' AND `account_key` = '1_kaer_hq_douyin';

COMMIT;
