package cn.iocoder.yudao.module.social.service.screen;

import cn.iocoder.yudao.module.social.controller.admin.screen.vo.ScreenDashboardRespVO;

public interface ScreenDashboardService {

    ScreenDashboardRespVO getDashboard(String region, String date);

}
