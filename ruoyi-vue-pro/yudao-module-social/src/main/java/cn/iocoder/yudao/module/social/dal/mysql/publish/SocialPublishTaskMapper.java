package cn.iocoder.yudao.module.social.dal.mysql.publish;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskPageReqVO;
import cn.iocoder.yudao.module.social.dal.dataobject.publish.SocialPublishTaskDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SocialPublishTaskMapper extends BaseMapperX<SocialPublishTaskDO> {

    default PageResult<SocialPublishTaskDO> selectPage(SocialPublishTaskPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SocialPublishTaskDO>()
                .eqIfPresent(SocialPublishTaskDO::getAccountId, reqVO.getAccountId())
                .eqIfPresent(SocialPublishTaskDO::getPlatform, reqVO.getPlatform())
                .eqIfPresent(SocialPublishTaskDO::getStatus, reqVO.getStatus())
                .likeIfPresent(SocialPublishTaskDO::getTitle, reqVO.getTitle())
                .betweenIfPresent(SocialPublishTaskDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SocialPublishTaskDO::getId));
    }

}
