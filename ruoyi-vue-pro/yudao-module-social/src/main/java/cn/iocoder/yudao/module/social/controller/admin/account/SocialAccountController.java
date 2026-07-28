package cn.iocoder.yudao.module.social.controller.admin.account;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.social.controller.admin.account.vo.*;
import cn.iocoder.yudao.module.social.dal.dataobject.account.SocialAccountDO;
import cn.iocoder.yudao.module.social.service.account.SocialAccountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.List;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 营销账号")
@RestController
@RequestMapping("/social/account")
@Validated
public class SocialAccountController {

    @Resource
    private SocialAccountService socialAccountService;

    @PostMapping("/create")
    @Operation(summary = "创建社媒账号")
    @PreAuthorize("@ss.hasPermission('social:account:create')")
    public CommonResult<Long> createAccount(@Valid @RequestBody SocialAccountSaveReqVO createReqVO) {
        return success(socialAccountService.createAccount(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新社媒账号")
    @PreAuthorize("@ss.hasPermission('social:account:update')")
    public CommonResult<Boolean> updateAccount(@Valid @RequestBody SocialAccountSaveReqVO updateReqVO) {
        socialAccountService.updateAccount(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除社媒账号")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('social:account:delete')")
    public CommonResult<Boolean> deleteAccount(@RequestParam("id") Long id) {
        socialAccountService.deleteAccount(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得社媒账号")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('social:account:query')")
    public CommonResult<SocialAccountRespVO> getAccount(@RequestParam("id") Long id) {
        SocialAccountDO account = socialAccountService.getAccount(id);
        return success(BeanUtils.toBean(account, SocialAccountRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得社媒账号分页")
    @PreAuthorize("@ss.hasPermission('social:account:query')")
    public CommonResult<PageResult<SocialAccountRespVO>> getAccountPage(@Valid SocialAccountPageReqVO pageReqVO) {
        PageResult<SocialAccountDO> pageResult = socialAccountService.getAccountPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SocialAccountRespVO.class));
    }

    @GetMapping("/list-all-simple")
    @Operation(summary = "获得社媒账号精简列表")
    @PreAuthorize("@ss.hasPermission('social:account:query')")
    public CommonResult<List<SocialAccountRespVO>> getAccountList() {
        List<SocialAccountDO> list = socialAccountService.getAccountList();
        return success(BeanUtils.toBean(list, SocialAccountRespVO.class));
    }

    @PostMapping("/login")
    @Operation(summary = "发起社媒账号登录")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('social:account:login')")
    public CommonResult<SocialAccountLoginRespVO> startLogin(@RequestParam("id") Long id) {
        return success(socialAccountService.startLogin(id));
    }

    @GetMapping("/login-status")
    @Operation(summary = "查询社媒账号登录状态")
    @PreAuthorize("@ss.hasPermission('social:account:login')")
    public CommonResult<SocialAccountLoginRespVO> getLoginStatus(
            @RequestParam("id") Long id, @RequestParam("sessionId") String sessionId) {
        return success(socialAccountService.getLoginStatus(id, sessionId));
    }

    @PostMapping("/check")
    @Operation(summary = "检测社媒账号 Cookie 有效性")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('social:account:check')")
    public CommonResult<Boolean> checkAccount(@RequestParam("id") Long id) {
        return success(socialAccountService.checkAccount(id));
    }

}
