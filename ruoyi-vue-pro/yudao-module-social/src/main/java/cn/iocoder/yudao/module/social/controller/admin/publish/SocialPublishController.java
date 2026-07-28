package cn.iocoder.yudao.module.social.controller.admin.publish;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.framework.common.pojo.PageResult;
import cn.iocoder.yudao.framework.common.util.object.BeanUtils;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskCreateReqVO;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskPageReqVO;
import cn.iocoder.yudao.module.social.controller.admin.publish.vo.SocialPublishTaskRespVO;
import cn.iocoder.yudao.module.social.dal.dataobject.publish.SocialPublishTaskDO;
import cn.iocoder.yudao.module.social.service.publish.SocialPublishTaskService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 内容发布")
@RestController
@RequestMapping("/social/publish")
@Validated
public class SocialPublishController {

    @Resource
    private SocialPublishTaskService socialPublishTaskService;

    @PostMapping("/create")
    @Operation(summary = "创建发布任务")
    @PreAuthorize("@ss.hasPermission('social:publish:create')")
    public CommonResult<Long> createTask(@Valid @RequestBody SocialPublishTaskCreateReqVO createReqVO) {
        return success(socialPublishTaskService.createTask(createReqVO));
    }

    @GetMapping("/get")
    @Operation(summary = "获得发布任务")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('social:publish:query')")
    public CommonResult<SocialPublishTaskRespVO> getTask(@RequestParam("id") Long id) {
        SocialPublishTaskDO task = socialPublishTaskService.getTask(id);
        return success(BeanUtils.toBean(task, SocialPublishTaskRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得发布任务分页")
    @PreAuthorize("@ss.hasPermission('social:publish:query')")
    public CommonResult<PageResult<SocialPublishTaskRespVO>> getTaskPage(@Valid SocialPublishTaskPageReqVO pageReqVO) {
        PageResult<SocialPublishTaskDO> pageResult = socialPublishTaskService.getTaskPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, SocialPublishTaskRespVO.class));
    }

    @PostMapping("/sync-status")
    @Operation(summary = "同步发布任务状态")
    @Parameter(name = "id", description = "编号", required = true)
    @PreAuthorize("@ss.hasPermission('social:publish:query')")
    public CommonResult<Boolean> syncTaskStatus(@RequestParam("id") Long id) {
        socialPublishTaskService.syncTaskStatus(id);
        return success(true);
    }

}
