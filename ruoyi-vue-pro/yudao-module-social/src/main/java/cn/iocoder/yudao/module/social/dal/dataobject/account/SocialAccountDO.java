package cn.iocoder.yudao.module.social.dal.dataobject.account;

import cn.iocoder.yudao.framework.mybatis.core.dataobject.BaseDO;
import com.baomidou.mybatisplus.annotation.KeySequence;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.*;

/**
 * 社交媒体账号 DO
 */
@TableName("social_account")
@KeySequence("social_account_seq")
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SocialAccountDO extends BaseDO {

    @TableId
    private Long id;

    /** 账号显示名称 */
    private String name;

    /** 平台：douyin / kuaishou / xiaohongshu 等 */
    private String platform;

    /** 对接 social-auto-upload 的账号标识（含租户隔离） */
    private String accountKey;

    /** 状态：0失效 1有效 2未检测 */
    private Integer status;

    /** Cookie 文件路径 */
    private String cookiePath;

    /** 备注 */
    private String remark;

}
