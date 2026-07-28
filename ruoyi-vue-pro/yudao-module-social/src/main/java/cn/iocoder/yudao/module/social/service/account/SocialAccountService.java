package cn.iocoder.yudao.module.social.service.account;

import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.SocialAccountLoginRespVO;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.SocialAccountPageReqVO;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.SocialAccountSaveReqVO;
import cn.iocoder.yudao.module.social.dal.dataobject.account.SocialAccountDO;

import java.util.List;

public interface SocialAccountService {

    Long createAccount(SocialAccountSaveReqVO createReqVO);

    void updateAccount(SocialAccountSaveReqVO updateReqVO);

    void deleteAccount(Long id);

    SocialAccountDO getAccount(Long id);

    PageResult<SocialAccountDO> getAccountPage(SocialAccountPageReqVO pageReqVO);

    List<SocialAccountDO> getAccountList();

    SocialAccountLoginRespVO startLogin(Long id);

    SocialAccountLoginRespVO getLoginStatus(Long id, String sessionId);

    Boolean checkAccount(Long id);

}
