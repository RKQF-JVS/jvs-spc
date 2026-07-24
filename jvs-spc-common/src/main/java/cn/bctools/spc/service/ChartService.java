package cn.bctools.spc.service;

import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.model.ChartResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 控制图服务
 */
public interface ChartService {

    /**
     * 生成控制图
     *
     * @param inspectionItemId 检测项目ID
     * @return 控制图计算结果
     */
    ChartResult generateChart(String inspectionItemId);

    /**
     * 生成控制图（带时间范围筛选）
     *
     * @param inspectionItemId 检测项目ID
     * @param startTime        开始时间
     * @param endTime          结束时间
     * @param timeField        时间字段：CREATE（录入时间）/ INSPECT（检测时间），null 则不筛选
     * @return 控制图计算结果
     */
    ChartResult generateChart(String inspectionItemId, LocalDateTime startTime, LocalDateTime endTime, String timeField);

    ChartResult generateChart(InspectionItem item, List<InspectionData> dataList);
}
