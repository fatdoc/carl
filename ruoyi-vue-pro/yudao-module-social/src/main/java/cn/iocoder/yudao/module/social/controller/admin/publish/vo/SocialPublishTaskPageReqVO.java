package cn.iocoder.yudao.module.social.controller.admin.publish.vo;

import cn.iocoder.yudao.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

import static cn.iocoder.yudao.framework.common.util.date.DateUtils.FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND;

@Schema(description = "管理后台 - 发布任务分页 Request VO")
@Data
@EqualsAndHashCode(callSuper = true)
public class SocialPublishTaskPageReqVO extends PageParam {

    @Schema(description = "账号编号")
    private Long accountId;

    @Schema(description = "平台")
    private String platform;

    @Schema(description = "状态")
    private Integer status;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "创建时间")
    @DateTimeFormat(pattern = FORMAT_YEAR_MONTH_DAY_HOUR_MINUTE_SECOND)
    private LocalDateTime[] createTime;

}
