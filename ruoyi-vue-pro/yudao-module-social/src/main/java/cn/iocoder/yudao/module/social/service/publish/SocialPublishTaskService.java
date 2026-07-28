package cn.iocoder.yudao.module.social.service.publish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskCreateReqVO;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskPageReqVO;
import cn.iocoder.yudao.module.social.dal.dataobject.publish.SocialPublishTaskDO;

public interface SocialPublishTaskService {

    Long createTask(SocialPublishTaskCreateReqVO createReqVO);

    SocialPublishTaskDO getTask(Long id);

    PageResult<SocialPublishTaskDO> getTaskPage(SocialPublishTaskPageReqVO pageReqVO);

    void syncTaskStatus(Long id);

}
