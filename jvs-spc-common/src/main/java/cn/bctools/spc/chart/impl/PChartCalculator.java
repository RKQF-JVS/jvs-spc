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
 * P 图计算器（不良率控制图）
 *
 * <pre>
 * p = 不良数 d / 抽检数 n
 * CL  = pbar = 总不良数 / 总抽检数
 * UCL = pbar + 3 × √[pbar × (1 - pbar) / n]
 * LCL = max(0, pbar - 3 × √[pbar × (1 - pbar) / n])
 * </pre>
 */
@Component
public class PChartCalculator implements IControlChartCalculator {

    @Override
    public String getChartName() {
        return "不良率控制图";
    }

    @Override
    public DataTypeEnum getSupportedDataType() {
        return DataTypeEnum.ATTRIBUTE_P;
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

        // 计算总不良数和总抽检数
        int totalDefect = 0;
        int totalSample = 0;
        for (InspectionData data : dataList) {
            int defectCount = data.getDefectCount() != null ? data.getDefectCount() : 0;
            int sampleCount = data.getSampleCount() != null ? data.getSampleCount() : 0;
            totalDefect += defectCount;
            totalSample += sampleCount;
        }

        // pbar = 总不良数 / 总抽检数
        BigDecimal pbar = totalSample > 0
                ? BigDecimal.valueOf(totalDefect).divide(BigDecimal.valueOf(totalSample),
                        ChartConstants.CALC_SCALE, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        // 计算每个点的不良率
        List<ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < dataList.size(); i++) {
            InspectionData data = dataList.get(i);
            int defectCount = data.getDefectCount() != null ? data.getDefectCount() : 0;
            int sampleCount = data.getSampleCount() != null ? data.getSampleCount() : 1;

            BigDecimal p = BigDecimal.valueOf(defectCount).divide(BigDecimal.valueOf(sampleCount),
                    ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);
            points.add(ChartCalcUtils.createPoint(i + 1, p));
        }

        // 使用平均n计算展示用控制限
        double avgN = totalSample / (double) dataList.size();
        double pbarVal = pbar.doubleValue();
        double sigmaP = Math.sqrt(pbarVal * (1 - pbarVal) / avgN);
        BigDecimal ucl = BigDecimal.valueOf(pbarVal + ChartConstants.THREE_SIGMA.doubleValue() * sigmaP)
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);
        BigDecimal lcl = BigDecimal.valueOf(Math.max(0, pbarVal - ChartConstants.THREE_SIGMA.doubleValue() * sigmaP))
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);

        SubChart pChart = new SubChart();
        pChart.setName(SubChartType.PROPORTION.getChartName());
        pChart.setCl(pbar);
        pChart.setUcl(ucl);
        pChart.setLcl(lcl);
        pChart.setDataPoints(points);

        List<SubChart> subCharts = new ArrayList<>();
        subCharts.add(pChart);
        result.setSubCharts(subCharts);
        result.setPoints(points);
        return result;
    }

    /**
     * 创建空子图框架
     */
    private List<SubChart> createEmptySubCharts() {
        List<SubChart> subCharts = new ArrayList<>();
        SubChart pSub = new SubChart();
        pSub.setName(SubChartType.PROPORTION.getChartName());
        pSub.setDataPoints(new ArrayList<>());
        subCharts.add(pSub);
        return subCharts;
    }
}
