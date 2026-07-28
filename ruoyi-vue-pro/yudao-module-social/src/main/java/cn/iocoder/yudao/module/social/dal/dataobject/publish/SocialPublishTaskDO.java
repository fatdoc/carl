package cn.iocoder.yudao.module.social.dal.dataobject.publish;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

import java.time.LocalDateTime;

/**
 * 社交媒体发布任务 DO
 */
@TableName("social_publish_task")
@KeySequence("social_publish_task_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialPublishTaskDO extends BaseDO {

    @TableId
    private Long id;

    /** 关联社媒账号 */
    private Long accountId;

    /** 平台 */
    private String platform;

    /** 账号标识 */
    private String accountKey;

    /** 标题 */
    private String title;

    /** 描述 */
    private String description;

    /** 标签，逗号分隔 */
    private String tags;

    /** 视频文件 URL（芋道文件服务） */
    private String fileUrl;

    /** 视频本地路径（供 Python 服务使用） */
    private String filePath;

    /** 定时发布时间 */
    private LocalDateTime scheduleTime;

    /** 状态：0待发布 1发布中 2成功 3失败 */
    private Integer status;

    /** 外部任务 ID（Python 服务 job_id） */
    private String externalJobId;

    /** 错误信息 */
    private String errorMsg;

}
