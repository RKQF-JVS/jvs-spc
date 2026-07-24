package cn.bctools.spc.chart.impl;

import cn.bctools.spc.chart.IControlChartCalculator;
import cn.bctools.spc.chart.constant.ChartCalcUtils;
import cn.bctools.spc.chart.constant.ChartConstants;
import cn.bctools.spc.chart.constant.SubChartType;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.model.ChartConfig;
import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.model.ChartResult.SubChart;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * C 图计算器（缺陷数控制图）
 *
 * <pre>
 * CL  = cbar = 总缺陷数 / 检查单位数
 * UCL = cbar + 3 × √cbar
 * LCL = max(0, cbar - 3 × √cbar)
 * </pre>
 */
@Component
public class CChartCalculator implements IControlChartCalculator {

    @Override
    public String getChartName() {
        return "缺陷数控制图";
    }

    @Override
    public DataTypeEnum getSupportedDataType() {
        return DataTypeEnum.ATTRIBUTE_C;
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

        // 计算总缺陷数
        int totalDefect = 0;
        for (InspectionData data : dataList) {
            totalDefect += data.getDefectCount() != null ? data.getDefectCount() : 0;
        }

        // cbar = 总缺陷数 / 检查单位数
        BigDecimal cbar = BigDecimal.valueOf(totalDefect)
                .divide(BigDecimal.valueOf(dataList.size()), ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);

        // 控制限
        BigDecimal sqrtCbar = BigDecimal.valueOf(Math.sqrt(cbar.doubleValue()))
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);
        BigDecimal ucl = cbar.add(ChartConstants.THREE_SIGMA.multiply(sqrtCbar))
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);
        BigDecimal lcl = cbar.subtract(ChartConstants.THREE_SIGMA.multiply(sqrtCbar));
        lcl = lcl.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO
                : lcl.setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);

        // 数据点
        List<ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < dataList.size(); i++) {
            int defectCount = dataList.get(i).getDefectCount() != null
                    ? dataList.get(i).getDefectCount() : 0;
            points.add(ChartCalcUtils.createPoint(i + 1, BigDecimal.valueOf(defectCount)));
        }

        SubChart cChart = new SubChart();
        cChart.setName(SubChartType.COUNT.getChartName());
        cChart.setCl(cbar);
        cChart.setUcl(ucl);
        cChart.setLcl(lcl);
        cChart.setDataPoints(points);

        List<SubChart> subCharts = new ArrayList<>();
        subCharts.add(cChart);
        result.setSubCharts(subCharts);
        result.setPoints(points);
        return result;
    }

    /**
     * 创建空子图框架
     */
    private List<SubChart> createEmptySubCharts() {
        List<SubChart> subCharts = new ArrayList<>();
        SubChart cSub = new SubChart();
        cSub.setName(SubChartType.COUNT.getChartName());
        cSub.setDataPoints(new ArrayList<>());
        subCharts.add(cSub);
        return subCharts;
    }
}
