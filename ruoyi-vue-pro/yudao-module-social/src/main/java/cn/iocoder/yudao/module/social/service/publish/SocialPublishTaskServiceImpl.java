package cn.iocoder.yudao.module.social.service.publish;

import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskCreateReqVO;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskPageReqVO;
import cn.iocoder.yudao.module.social.dal.dataobject.account.SocialAccountDO;
import cn.iocoder.yudao.module.social.dal.dataobject.publish.SocialPublishTaskDO;
import cn.iocoder.yudao.module.social.dal.mysql.publish.SocialPublishTaskMapper;
import cn.iocoder.yudao.module.social.enums.SocialPublishStatusEnum;
import cn.iocoder.yudao.module.social.framework.sau.client.SauServiceClient;
import cn.iocoder.yudao.module.social.framework.sau.config.SauServiceProperties;
import cn.iocoder.yudao.module.social.service.account.SocialAccountService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.io.File;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.UUID;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.social.enums.ErrorCodeConstants.ACCOUNT_NOT_EXISTS;
import static cn.iocoder.yudao.module.social.enums.ErrorCodeConstants.PUBLISH_TASK_NOT_EXISTS;

@Service
@Validated
@Slf4j
public class SocialPublishTaskServiceImpl implements SocialPublishTaskService {

    private static final DateTimeFormatter SCHEDULE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Resource
    private SocialPublishTaskMapper socialPublishTaskMapper;
    @Resource
    private SocialAccountService socialAccountService;
    @Resource
    private SauServiceClient sauServiceClient;
    @Resource
    private SauServiceProperties sauServiceProperties;

    @Override
    public Long createTask(SocialPublishTaskCreateReqVO createReqVO) {
        SocialAccountDO account = socialAccountService.getAccount(createReqVO.getAccountId());
        if (account == null) {
            throw exception(ACCOUNT_NOT_EXISTS);
        }

        String localPath = downloadToLocal(createReqVO.getFileUrl());

        SocialPublishTaskDO task = BeanUtils.toBean(createReqVO, SocialPublishTaskDO.class);
        task.setPlatform(account.getPlatform());
        task.setAccountKey(account.getAccountKey());
        task.setFilePath(localPath);
        task.setStatus(SocialPublishStatusEnum.PENDING.getStatus());
        socialPublishTaskMapper.insert(task);

        try {
            String schedule = createReqVO.getScheduleTime() != null
                    ? createReqVO.getScheduleTime().format(SCHEDULE_FORMAT) : null;
            Map<String, Object> result = sauServiceClient.publishVideo(
                    account.getPlatform(), account.getAccountKey(), localPath,
                    createReqVO.getTitle(), createReqVO.getDescription(),
                    createReqVO.getTags(), schedule);
            task.setExternalJobId((String) result.get("job_id"));
            task.setStatus(SocialPublishStatusEnum.RUNNING.getStatus());
            socialPublishTaskMapper.updateById(task);
        } catch (Exception e) {
            log.error("[createTask] 调用发布服务失败, taskId={}", task.getId(), e);
            task.setStatus(SocialPublishStatusEnum.FAILED.getStatus());
            task.setErrorMsg(e.getMessage());
            socialPublishTaskMapper.updateById(task);
        }
        return task.getId();
    }

    @Override
    public SocialPublishTaskDO getTask(Long id) {
        return socialPublishTaskMapper.selectById(id);
    }

    @Override
    public PageResult<SocialPublishTaskDO> getTaskPage(SocialPublishTaskPageReqVO pageReqVO) {
        return socialPublishTaskMapper.selectPage(pageReqVO);
    }

    @Override
    public void syncTaskStatus(Long id) {
        SocialPublishTaskDO task = socialPublishTaskMapper.selectById(id);
        if (task == null) {
            throw exception(PUBLISH_TASK_NOT_EXISTS);
        }
        if (StrUtil.isBlank(task.getExternalJobId())) {
            return;
        }
        Map<String, Object> result = sauServiceClient.getPublishJob(task.getExternalJobId());
        String status = (String) result.get("status");
        if ("success".equals(status)) {
            task.setStatus(SocialPublishStatusEnum.SUCCESS.getStatus());
        } else if ("failed".equals(status)) {
            task.setStatus(SocialPublishStatusEnum.FAILED.getStatus());
            task.setErrorMsg((String) result.get("message"));
        } else if ("running".equals(status)) {
            task.setStatus(SocialPublishStatusEnum.RUNNING.getStatus());
        }
        socialPublishTaskMapper.updateById(task);
    }

    private String downloadToLocal(String fileUrl) {
        String basePath = StrUtil.blankToDefault(sauServiceProperties.getVideoBasePath(),
                System.getProperty("user.home") + "/social-upload-videos");
        FileUtil.mkdir(basePath);
        String fileName = UUID.randomUUID() + "_" + FileUtil.getName(fileUrl);
        File target = new File(basePath, fileName);
        HttpUtil.downloadFile(fileUrl, target);
        return target.getAbsolutePath();
    }

}
