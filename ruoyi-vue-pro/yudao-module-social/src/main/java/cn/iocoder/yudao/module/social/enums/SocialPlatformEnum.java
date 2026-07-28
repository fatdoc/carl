package cn.iocoder.yudao.module.social.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 社交媒体平台枚举
 */
@Getter
@AllArgsConstructor
public enum SocialPlatformEnum {

    DOUYIN("douyin", "抖音"),
    KUAISHOU("kuaishou", "快手"),
    XIAOHONGSHU("xiaohongshu", "小红书"),
    BILIBILI("bilibili", "B站"),
    TENCENT("tencent", "视频号"),
    YOUTUBE("youtube", "YouTube");

    private final String code;
    private final String name;

}
