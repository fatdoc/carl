package cn.iocoder.yudao.module.social.framework.sau.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Social Auto Upload 服务配置
 */
@Component
@ConfigurationProperties(prefix = "yudao.social.sau")
@Data
public class SauServiceProperties {

    /** 服务地址 */
    private String baseUrl = "http://127.0.0.1:5410";

    /** 视频文件本地根目录（与 social-auto-upload 共享） */
    private String videoBasePath = "";

}
