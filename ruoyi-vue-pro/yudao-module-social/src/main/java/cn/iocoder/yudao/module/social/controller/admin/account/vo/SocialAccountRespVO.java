package cn.iocoder.yudao.module.social.controller.admin.account.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 社媒账号 Response VO")
@Data
public class SocialAccountRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "账号名称")
    private String name;

    @Schema(description = "平台")
    private String platform;

    @Schema(description = "账号标识")
    private String accountKey;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "Cookie 路径")
    private String cookiePath;

    @Schema(description = "备注")
    private String remark;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
