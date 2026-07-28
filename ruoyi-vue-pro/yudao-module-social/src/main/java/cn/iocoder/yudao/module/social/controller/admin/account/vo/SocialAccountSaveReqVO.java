package cn.iocoder.yudao.module.social.controller.admin.account.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 社媒账号新增/修改 Request VO")
@Data
public class SocialAccountSaveReqVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "账号名称", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "账号名称不能为空")
    private String name;

    @Schema(description = "平台", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "平台不能为空")
    private String platform;

    @Schema(description = "备注")
    private String remark;

}
