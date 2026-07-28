package cn.iocoder.yudao.module.social.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 发布任务状态
 */
@Getter
@AllArgsConstructor
public enum SocialPublishStatusEnum {

    PENDING(0, "待发布"),
    RUNNING(1, "发布中"),
    SUCCESS(2, "成功"),
    FAILED(3, "失败");

    private final Integer status;
    private final String name;

}
