package cn.iocoder.yudao.module.social.controller.admin.publish.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Schema(description = "管理后台 - 发布任务 Response VO")
@Data
public class SocialPublishTaskRespVO {

    @Schema(description = "编号")
    private Long id;

    @Schema(description = "账号编号")
    private Long accountId;

    @Schema(description = "平台")
    private String platform;

    @Schema(description = "账号标识")
    private String accountKey;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "描述")
    private String description;

    @Schema(description = "标签")
    private String tags;

    @Schema(description = "视频文件 URL")
    private String fileUrl;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "外部任务 ID")
    private String externalJobId;

    @Schema(description = "错误信息")
    private String errorMsg;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

}
