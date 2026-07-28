package cn.iocoder.yudao.module.social.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Schema(description = "管理后台 - 创建发布任务 Request VO")
@Data
public class SocialPublishTaskCreateReqVO {

    @Schema(description = "账号编号", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotNull(message = "账号编号不能为空")
    private Long accountId;

    @Schema(description = "标题", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "标题不能为空")
    private String title;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "标签，逗号分隔")
    private String tags;

    @Schema(description = "视频文件 URL", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotEmpty(message = "视频文件不能为空")
    private String fileUrl;

    @Schema(description = "定时发布时间")
    private LocalDateTime scheduleTime;

}
