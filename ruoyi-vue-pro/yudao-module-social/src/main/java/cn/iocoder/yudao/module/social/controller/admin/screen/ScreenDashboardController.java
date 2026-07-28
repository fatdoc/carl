package cn.iocoder.yudao.module.social.controller.admin.screen;

import cn.iocoder.yudao.framework.common.pojo.CommonResult;
import cn.iocoder.yudao.module.social.controller.admin.screen.vo.ScreenDashboardRespVO;
import cn.iocoder.yudao.module.social.service.screen.ScreenDashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;

import static cn.iocoder.yudao.framework.common.pojo.CommonResult.success;

@Tag(name = "管理后台 - 总部大屏")
@RestController
@RequestMapping("/social/screen")
@Validated
public class ScreenDashboardController {

    @Resource
    private ScreenDashboardService screenDashboardService;

    @GetMapping("/dashboard")
    @Operation(summary = "获取总部大屏数据（Mock）")
    @PreAuthorize("@ss.hasPermission('social:screen:query')")
    public CommonResult<ScreenDashboardRespVO> getDashboard(
            @Parameter(description = "区域：全国/华东/华南/华北/华中/西南/西北")
            @RequestParam(value = "region", required = false, defaultValue = "全国") String region,
            @Parameter(description = "统计日期 yyyy-MM-dd")
            @RequestParam(value = "date", required = false) String date) {
        return success(screenDashboardService.getDashboard(region, date));
    }

}
