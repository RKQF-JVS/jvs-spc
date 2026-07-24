package cn.bctools.spc.service;

import java.util.Map;

/**
 * 检测项运行状态计算服务
 * <p>根据异常记录和最新检测数据动态计算状态：异常(ABNORMAL)、预警(WARNING)、正常(NORMAL)</p>
 */
public interface RuntimeStatusService {

    /**
     * 计算单个检测项的运行状态
     *
     * @param inspectionItemId 检测项ID
     * @return NORMAL / WARNING / ABNORMAL
     */
    String calculateStatus(String inspectionItemId);

    /**
     * 批量计算所有检测项的运行状态
     *
     * @return key=检测项ID, value=状态
     */
    Map<String, String> calculateAllStatus();
}
