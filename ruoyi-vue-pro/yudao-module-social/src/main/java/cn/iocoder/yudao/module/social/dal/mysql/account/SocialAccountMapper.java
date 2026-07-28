package cn.iocoder.yudao.module.social.dal.mysql.account;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.mybatis.core.mapper.BaseMapperX;
import cn.iocoder.yudao.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.SocialAccountPageReqVO;
import cn.iocoder.yudao.module.social.dal.dataobject.account.SocialAccountDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface SocialAccountMapper extends BaseMapperX<SocialAccountDO> {

    default PageResult<SocialAccountDO> selectPage(SocialAccountPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<SocialAccountDO>()
                .likeIfPresent(SocialAccountDO::getName, reqVO.getName())
                .eqIfPresent(SocialAccountDO::getPlatform, reqVO.getPlatform())
                .eqIfPresent(SocialAccountDO::getStatus, reqVO.getStatus())
                .betweenIfPresent(SocialAccountDO::getCreateTime, reqVO.getCreateTime())
                .orderByDesc(SocialAccountDO::getId));
    }

    default SocialAccountDO selectByAccountKey(String accountKey) {
        return selectOne(SocialAccountDO::getAccountKey, accountKey);
    }

}
