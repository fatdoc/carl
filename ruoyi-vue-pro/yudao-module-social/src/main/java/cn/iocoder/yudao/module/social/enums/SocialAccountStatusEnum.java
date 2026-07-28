package cn.iocoder.yudao.module.social.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 社媒账号状态
 */
@Getter
@AllArgsConstructor
public enum SocialAccountStatusEnum {

    INVALID(0, "失效"),
    VALID(1, "有效"),
    UNKNOWN(2, "未检测");

    private final Integer status;
    private final String name;

}
