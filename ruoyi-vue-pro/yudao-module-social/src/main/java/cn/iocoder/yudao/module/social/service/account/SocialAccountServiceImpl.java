package cn.iocoder.yudao.module.social.service.account;

import cn.hutool.core.util.StrUtil;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.framework.tenant.core.context.TenantContextHolder;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.SocialAccountLoginRespVO;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.SocialAccountPageReqVO;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.SocialAccountSaveReqVO;
import cn.iocoder.yudao.module.social.dal.dataobject.account.SocialAccountDO;
import cn.iocoder.yudao.module.social.dal.mysql.account.SocialAccountMapper;
import cn.iocoder.yudao.module.social.enums.SocialAccountStatusEnum;
import cn.iocoder.yudao.module.social.framework.sau.client.SauServiceClient;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

import static cn.iocoder.yudao.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.iocoder.yudao.module.social.enums.ErrorCodeConstants.ACCOUNT_KEY_DUPLICATE;
import static cn.iocoder.yudao.module.social.enums.ErrorCodeConstants.ACCOUNT_NOT_EXISTS;

@Service
@Validated
public class SocialAccountServiceImpl implements SocialAccountService {

    @Resource
    private SocialAccountMapper socialAccountMapper;
    @Resource
    private SauServiceClient sauServiceClient;

    @Override
    public Long createAccount(SocialAccountSaveReqVO createReqVO) {
        String accountKey = buildAccountKey(createReqVO.getPlatform(), createReqVO.getName());
        if (socialAccountMapper.selectByAccountKey(accountKey) != null) {
            throw exception(ACCOUNT_KEY_DUPLICATE);
        }
        SocialAccountDO account = BeanUtils.toBean(createReqVO, SocialAccountDO.class);
        account.setAccountKey(accountKey);
        account.setStatus(SocialAccountStatusEnum.UNKNOWN.getStatus());
        account.setCookiePath("cookies/" + createReqVO.getPlatform() + "_" + accountKey + ".json");
        socialAccountMapper.insert(account);
        return account.getId();
    }

    @Override
    public void updateAccount(SocialAccountSaveReqVO updateReqVO) {
        validateAccountExists(updateReqVO.getId());
        SocialAccountDO updateObj = BeanUtils.toBean(updateReqVO, SocialAccountDO.class);
        socialAccountMapper.updateById(updateObj);
    }

    @Override
    public void deleteAccount(Long id) {
        validateAccountExists(id);
        socialAccountMapper.deleteById(id);
    }

    @Override
    public SocialAccountDO getAccount(Long id) {
        return socialAccountMapper.selectById(id);
    }

    @Override
    public PageResult<SocialAccountDO> getAccountPage(SocialAccountPageReqVO pageReqVO) {
        return socialAccountMapper.selectPage(pageReqVO);
    }

    @Override
    public List<SocialAccountDO> getAccountList() {
        return socialAccountMapper.selectList();
    }

    @Override
    public SocialAccountLoginRespVO startLogin(Long id) {
        SocialAccountDO account = validateAccountExists(id);
        Map<String, Object> result = sauServiceClient.startLogin(account.getPlatform(), account.getAccountKey());
        SocialAccountLoginRespVO resp = new SocialAccountLoginRespVO();
        resp.setSessionId((String) result.get("session_id"));
        resp.setStatus((String) result.get("status"));
        return resp;
    }

    @Override
    public SocialAccountLoginRespVO getLoginStatus(Long id, String sessionId) {
        SocialAccountDO account = validateAccountExists(id);
        Map<String, Object> result = sauServiceClient.getLoginStatus(sessionId);
        SocialAccountLoginRespVO resp = new SocialAccountLoginRespVO();
        resp.setSessionId(sessionId);
        resp.setStatus((String) result.get("status"));
        resp.setQrcodeDataUrl((String) result.get("qrcode_data_url"));
        resp.setMessage((String) result.get("message"));

        if ("success".equals(resp.getStatus())) {
            account.setStatus(SocialAccountStatusEnum.VALID.getStatus());
            socialAccountMapper.updateById(account);
        } else if ("failed".equals(resp.getStatus())) {
            account.setStatus(SocialAccountStatusEnum.INVALID.getStatus());
            socialAccountMapper.updateById(account);
        }
        return resp;
    }

    @Override
    public Boolean checkAccount(Long id) {
        SocialAccountDO account = validateAccountExists(id);
        Map<String, Object> result = sauServiceClient.checkAccount(account.getPlatform(), account.getAccountKey());
        Boolean valid = (Boolean) result.get("valid");
        account.setStatus(Boolean.TRUE.equals(valid)
                ? SocialAccountStatusEnum.VALID.getStatus()
                : SocialAccountStatusEnum.INVALID.getStatus());
        socialAccountMapper.updateById(account);
        return valid;
    }

    private SocialAccountDO validateAccountExists(Long id) {
        SocialAccountDO account = socialAccountMapper.selectById(id);
        if (account == null) {
            throw exception(ACCOUNT_NOT_EXISTS);
        }
        return account;
    }

    private String buildAccountKey(String platform, String name) {
        Long tenantId = TenantContextHolder.getTenantId();
        String safeName = StrUtil.blankToDefault(name, "default").replaceAll("[^a-zA-Z0-9_\\u4e00-\\u9fa5]", "_");
        if (tenantId != null) {
            return tenantId + "_" + safeName;
        }
        return safeName;
    }

}
