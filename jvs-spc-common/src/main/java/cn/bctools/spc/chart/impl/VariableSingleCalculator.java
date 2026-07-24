package cn.bctools.spc.chart.impl;

import cn.bctools.spc.chart.IControlChartCalculator;
import cn.bctools.spc.chart.constant.CapabilityCalculator;
import cn.bctools.spc.chart.constant.ChartCalcUtils;
import cn.bctools.spc.chart.constant.SubChartType;
import cn.bctools.spc.chart.subchart.IndividualSubChart;
import cn.bctools.spc.chart.subchart.MovingRangeSubChart;
import cn.bctools.spc.chart.subchart.SubChartContext;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.model.ChartConfig;
import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.model.ChartResult.SubChart;
import cn.hutool.core.collection.CollectionUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * I-MR 控制图计算器（单值-移动极差控制图）
 * <p>委托 {@link IndividualSubChart} 和 {@link MovingRangeSubChart} 完成子图计算</p>
 */
@Component
@AllArgsConstructor
public class VariableSingleCalculator implements IControlChartCalculator {

    private final IndividualSubChart individualSubChart;
    private final MovingRangeSubChart movingRangeSubChart;

    @Override
    public String getChartName() {
        return "单值-移动极差控制图";
    }

    @Override
    public DataTypeEnum getSupportedDataType() {
        return DataTypeEnum.VARIABLE_SINGLE;
    }

    @Override
    public boolean supportsCapability() {
        return true;
    }

    @Override
    public ChartResult calculate(List<InspectionData> dataList, ChartConfig config) {
        ChartResult result = new ChartResult();
        result.setDataType(getSupportedDataType());

        if (dataList == null || dataList.isEmpty()) {
            result.setSubCharts(createEmptySubCharts());
            result.setPoints(new ArrayList<>());
            return result;
        }

        // 提取单值
        List<BigDecimal> values = new ArrayList<>();
        for (InspectionData data : dataList) {
            List<BigDecimal> samples = ChartCalcUtils.parseValues(data);
            if (CollectionUtil.isNotEmpty(samples)) {
                values.add(samples.get(0));
            }
        }
        if (values.isEmpty()) {
            result.setSubCharts(createEmptySubCharts());
            result.setPoints(new ArrayList<>());
            return result;
        }

        // 计算移动极差
        List<BigDecimal> mrValues = new ArrayList<>();
        for (int i = 1; i < values.size(); i++) {
            mrValues.add(values.get(i).subtract(values.get(i - 1)).abs());
        }

        BigDecimal xbar = ChartCalcUtils.mean(values);
        BigDecimal mrbar = mrValues.isEmpty() ? BigDecimal.ZERO : ChartCalcUtils.mean(mrValues);

        // 构建上下文并委托子图计算
        SubChartContext context = SubChartContext.builder()
                .individualValues(values)
                .movingRangeValues(mrValues)
                .individualMean(xbar)
                .movingRangeMean(mrbar)
                .config(config)
                .build();

        SubChart iChart = individualSubChart.calculate(context);
        SubChart mrChart = movingRangeSubChart.calculate(context);

        List<SubChart> subCharts = new ArrayList<>();
        subCharts.add(iChart);
        subCharts.add(mrChart);
        result.setSubCharts(subCharts);

        // 过程能力
        BigDecimal sigma = ChartCalcUtils.stdDev(values);
        result.setCapability(CapabilityCalculator.calculate(sigma, xbar, config, values));

        // 主数据点用I图
        result.setPoints(iChart.getDataPoints());

        return result;
    }

    /**
     * 创建空子图框架
     */
    private List<SubChart> createEmptySubCharts() {
        List<SubChart> subCharts = new ArrayList<>();
        SubChart iSub = new SubChart();
        iSub.setName(SubChartType.INDIVIDUAL.getChartName());
        iSub.setDataPoints(new ArrayList<>());
        subCharts.add(iSub);
        SubChart mrSub = new SubChart();
        mrSub.setName(SubChartType.MOVING_RANGE.getChartName());
        mrSub.setDataPoints(new ArrayList<>());
        subCharts.add(mrSub);
        return subCharts;
    }
}
