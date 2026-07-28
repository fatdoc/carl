package cn.iocoder.yudao.module.social.framework.sau.client;

import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.util.http.HttpUtils;
import cn.iocoder.yudao.framework.common.util.json.JsonUtils;
import cn.iocoder.yudao.module.social.framework.sau.config.SauServiceProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.HashMap;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.social.enums.ErrorCodeConstants.SAU_SERVICE_ERROR;

/**
 * Social Auto Upload HTTP 客户端
 */
@Component
@Slf4j
public class SauServiceClient {

    @Resource
    private SauServiceProperties properties;

    public Map<String, Object> startLogin(String platform, String accountName) {
        Map<String, Object> body = new HashMap<>();
        body.put("platform", platform);
        body.put("account_name", accountName);
        body.put("headless", true);
        return post("/api/account/login", body);
    }

    public Map<String, Object> getLoginStatus(String sessionId) {
        return get("/api/account/login/" + sessionId);
    }

    public Map<String, Object> checkAccount(String platform, String accountName) {
        Map<String, Object> body = new HashMap<>();
        body.put("platform", platform);
        body.put("account_name", accountName);
        return post("/api/account/check", body);
    }

    public Map<String, Object> publishVideo(String platform, String accountName, String videoPath,
                                              String title, String description, String tags, String schedule) {
        Map<String, Object> body = new HashMap<>();
        body.put("platform", platform);
        body.put("account_name", accountName);
        body.put("video_path", videoPath);
        body.put("title", title);
        body.put("description", StrUtil.nullToEmpty(description));
        body.put("tags", StrUtil.nullToEmpty(tags));
        if (StrUtil.isNotBlank(schedule)) {
            body.put("schedule", schedule);
        }
        body.put("headless", true);
        return post("/api/publish/video", body);
    }

    public Map<String, Object> getPublishJob(String jobId) {
        return get("/api/publish/job/" + jobId);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> post(String path, Map<String, Object> body) {
        String url = properties.getBaseUrl() + path;
        String response = HttpUtils.post(url, MapUtil.of("Content-Type", "application/json"),
                JsonUtils.toJsonString(body));
        return parseResponse(response);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> get(String path) {
        String url = properties.getBaseUrl() + path;
        String response = HttpUtils.get(url, MapUtil.of("Content-Type", "application/json"));
        return parseResponse(response);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseResponse(String response) {
        log.debug("[SauServiceClient] response={}", response);
        Map<String, Object> result = JsonUtils.parseObject(response, Map.class);
        if (result == null) {
            throw exception(SAU_SERVICE_ERROR);
        }
        Object code = result.get("code");
        if (code instanceof Number && ((Number) code).intValue() != 0) {
            throw exception(SAU_SERVICE_ERROR);
        }
        Object data = result.get("data");
        if (data instanceof Map) {
            return (Map<String, Object>) data;
        }
        return result;
    }

}
