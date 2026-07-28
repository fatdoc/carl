package cn.iocoder.yudao.module.social.enums;

import cn.iocoder.yudao.framework.common.exception.ErrorCode;

/**
 * Social 错误码枚举类
 *
 * social 系统，使用 1-030-000-000 段
 */
public interface ErrorCodeConstants {

    ErrorCode ACCOUNT_NOT_EXISTS = new ErrorCode(1_030_001_000, "社媒账号不存在");
    ErrorCode ACCOUNT_KEY_DUPLICATE = new ErrorCode(1_030_001_001, "社媒账号标识已存在");
    ErrorCode PUBLISH_TASK_NOT_EXISTS = new ErrorCode(1_030_002_000, "发布任务不存在");
    ErrorCode SAU_SERVICE_ERROR = new ErrorCode(1_030_003_000, "社交媒体发布服务调用失败");

}
