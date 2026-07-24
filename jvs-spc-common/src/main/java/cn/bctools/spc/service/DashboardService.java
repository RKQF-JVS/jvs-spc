package cn.bctools.spc.service;

import cn.bctools.spc.vo.OverviewDashboardVo;

/**
 * 看板服务
 */
public interface DashboardService {

    /**
     * 获取总览看板数据
     */
    OverviewDashboardVo getOverview();
}
