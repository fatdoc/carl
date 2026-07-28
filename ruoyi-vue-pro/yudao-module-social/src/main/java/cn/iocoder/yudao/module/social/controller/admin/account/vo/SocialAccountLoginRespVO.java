package cn.iocoder.yudao.module.social.controller.admin.account.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "管理后台 - 社媒账号登录 Response VO")
@Data
public class SocialAccountLoginRespVO {

    @Schema(description = "登录会话 ID")
    private String sessionId;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "二维码 Data URL")
    private String qrcodeDataUrl;

    @Schema(description = "消息")
    private String message;

}
