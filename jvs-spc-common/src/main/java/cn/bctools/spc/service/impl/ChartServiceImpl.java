package cn.bctools.spc.service.impl;

import cn.bctools.common.exception.BusinessException;
import cn.bctools.spc.chart.ControlChartRegistry;
import cn.bctools.spc.chart.IControlChartCalculator;
import cn.bctools.spc.entity.FixedControlLimit;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.entity.InspectionItem;
import cn.bctools.spc.model.ChartConfig;
import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.service.ChartService;
import cn.bctools.spc.service.FixedControlLimitService;
import cn.bctools.spc.service.InspectionDataService;
import cn.bctools.spc.service.InspectionItemService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 控制图服务实现
 */
@Service
@AllArgsConstructor
public class ChartServiceImpl implements ChartService {

    private final ControlChartRegistry chartRegistry;
    private final InspectionItemService inspectionItemService;
    private final InspectionDataService inspectionDataService;
    private final FixedControlLimitService fixedControlLimitService;

    @Override
    public ChartResult generateChart(String inspectionItemId) {
        return generateChart(inspectionItemId, null, null, null);
    }

    @Override
    public ChartResult generateChart(String inspectionItemId, LocalDateTime startTime, LocalDateTime endTime, String timeField) {
        // 1. 获取检测项目配置
        InspectionItem item = inspectionItemService.getById(inspectionItemId);
        if (item == null) {
            throw new BusinessException("检测项目不存在");
        }

        // 2. 查询检测数据（支持时间范围筛选）
        var query = Wrappers.<InspectionData>lambdaQuery()
                .eq(InspectionData::getInspectionItemId, inspectionItemId);
        if (startTime != null && endTime != null && timeField != null) {
            if ("INSPECT".equalsIgnoreCase(timeField)) {
                query.ge(InspectionData::getInspectTime, startTime)
                     .le(InspectionData::getInspectTime, endTime);
            } else {
                // 默认按录入时间（createTime，继承自 BasalPo）
                query.ge(InspectionData::getCreateTime, startTime)
                     .le(InspectionData::getCreateTime, endTime);
            }
        }
        query.orderByAsc(InspectionData::getGroupIndex);
        List<InspectionData> dataList = inspectionDataService.list(query);

        return generateChart(item, dataList);
    }

    @Override
    public ChartResult generateChart(InspectionItem item, List<InspectionData> dataList) {
        String inspectionItemId = item.getId();
        // 3. 构建配置
        ChartConfig config = new ChartConfig();
        config.setUsl(item.getUsl());
        config.setLsl(item.getLsl());
        config.setTargetValue(item.getTargetValue());
        config.setCpkTarget(item.getCpkTarget());
        config.setSampleSize(parseGroupSize(item.getSamplingConfig()));

        // 4. 获取计算器并计算（按数据类型自动匹配）
        IControlChartCalculator calculator = chartRegistry.get(item.getDataType());
        ChartResult result = calculator.calculate(dataList, config);

        // 5. 如果已固化控制限，用固化值覆盖（数据点仍实时计算，控制限不变）
        if (fixedControlLimitService.isFixed(inspectionItemId)) {
            applyFixedLimits(result, inspectionItemId);
        }

        return result;
    }

    /**
     * 用固化控制限覆盖计算结果中的控制限
     */
    private void applyFixedLimits(ChartResult result, String inspectionItemId) {
        List<FixedControlLimit> fixedLimits = fixedControlLimitService.getByInspectionItem(inspectionItemId);
        if (fixedLimits.isEmpty()) {
            return;
        }
        Map<String, FixedControlLimit> limitMap = fixedLimits.stream()
                .collect(Collectors.toMap(FixedControlLimit::getSubChartName, f -> f, (a, b) -> b));
        if (result.getSubCharts() != null) {
            for (ChartResult.SubChart sub : result.getSubCharts()) {
                FixedControlLimit fixed = limitMap.get(sub.getName());
                if (fixed != null) {
                    sub.setCl(fixed.getCl());
                    sub.setUcl(fixed.getUcl());
                    sub.setLcl(fixed.getLcl());
                }
            }
        }
    }

    /**
     * 从抽样配置中解析每组数量（如"每小时5件"返回5）
     */
    private Integer parseGroupSize(String config) {
        if (config == null || config.trim().isEmpty()) {
            return null;
        }
        String num = config.replaceAll("[^0-9]", "");
        return num.isEmpty() ? null : Integer.parseInt(num);
    }
}
