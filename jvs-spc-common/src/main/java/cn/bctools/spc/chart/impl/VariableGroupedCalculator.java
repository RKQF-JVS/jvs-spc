package cn.bctools.spc.chart.impl;

import cn.bctools.spc.chart.IControlChartCalculator;
import cn.bctools.spc.chart.constant.CapabilityCalculator;
import cn.bctools.spc.chart.constant.ChartCalcUtils;
import cn.bctools.spc.chart.constant.ChartConstants;
import cn.bctools.spc.chart.constant.ControlLimitCoefficients;
import cn.bctools.spc.chart.constant.SubChartType;
import cn.bctools.spc.chart.subchart.RangeSubChart;
import cn.bctools.spc.chart.subchart.StandardDeviationSubChart;
import cn.bctools.spc.chart.subchart.SubChartContext;
import cn.bctools.spc.chart.subchart.XbarSubChart;
import cn.bctools.spc.entity.InspectionData;
import cn.bctools.spc.enums.DataTypeEnum;
import cn.bctools.spc.model.ChartConfig;
import cn.bctools.spc.model.ChartResult;
import cn.bctools.spc.model.ChartResult.SubChart;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * 分组计量型控制图计算器
 * <p>委托 {@link XbarSubChart}、{@link RangeSubChart}、{@link StandardDeviationSubChart} 完成子图计算</p>
 */
@Component
@AllArgsConstructor
public class VariableGroupedCalculator implements IControlChartCalculator {

    private final XbarSubChart xbarSubChart;
    private final RangeSubChart rangeSubChart;
    private final StandardDeviationSubChart stdDevSubChart;

    @Override
    public String getChartName() {
        return "分组计量型控制图";
    }

    @Override
    public DataTypeEnum getSupportedDataType() {
        return DataTypeEnum.VARIABLE_GROUPED;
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

        // 计算每组的 Xbar、R、S
        List<BigDecimal> xbarList = new ArrayList<>();
        List<BigDecimal> rList = new ArrayList<>();
        List<BigDecimal> sList = new ArrayList<>();

        for (InspectionData data : dataList) {
            List<BigDecimal> samples = ChartCalcUtils.parseValues(data);
            xbarList.add(ChartCalcUtils.mean(samples));
            rList.add(ChartCalcUtils.range(samples));
            sList.add(ChartCalcUtils.sampleStdDev(samples));
        }

        BigDecimal xbarbar = ChartCalcUtils.mean(xbarList);
        BigDecimal rbar = ChartCalcUtils.mean(rList);
        BigDecimal sbar = ChartCalcUtils.mean(sList);

        // 确定样本量
        int sampleSize = (config.getSampleSize() != null && config.getSampleSize() > 0)
                ? config.getSampleSize()
                : (dataList.get(0).getSampleCount() != null
                    ? dataList.get(0).getSampleCount()
                    : ChartConstants.DEFAULT_SAMPLE_SIZE);

        // 构建上下文并委托子图计算
        SubChartContext context = SubChartContext.builder()
                .groupMeans(xbarList)
                .groupRanges(rList)
                .groupStdDevs(sList)
                .overallMean(xbarbar)
                .meanRange(rbar)
                .meanStdDev(sbar)
                .sampleSize(sampleSize)
                .config(config)
                .build();

        SubChart xbarChart = xbarSubChart.calculate(context);
        SubChart rChart = rangeSubChart.calculate(context);
        SubChart sChart = stdDevSubChart.calculate(context);

        List<SubChart> subCharts = new ArrayList<>();
        subCharts.add(xbarChart);
        subCharts.add(rChart);
        subCharts.add(sChart);
        result.setSubCharts(subCharts);

        // 过程能力（sigma = Sbar / C4）
        BigDecimal c4 = ControlLimitCoefficients.getC4(sampleSize);
        BigDecimal sigma = sbar.divide(c4, ChartConstants.CALC_SCALE, RoundingMode.HALF_UP);
        List<BigDecimal> allRawValues = new ArrayList<>();
        for (InspectionData data : dataList) {
            allRawValues.addAll(ChartCalcUtils.parseValues(data));
        }
        result.setCapability(CapabilityCalculator.calculate(sigma, xbarbar, config, allRawValues));

        // 主数据点用Xbar图
        result.setPoints(xbarChart.getDataPoints());

        return result;
    }

    /**
     * 创建空子图框架
     */
    private List<SubChart> createEmptySubCharts() {
        List<SubChart> subCharts = new ArrayList<>();
        SubChart xbarSub = new SubChart();
        xbarSub.setName(SubChartType.XBAR.getChartName());
        xbarSub.setDataPoints(new ArrayList<>());
        subCharts.add(xbarSub);
        SubChart rSub = new SubChart();
        rSub.setName(SubChartType.RANGE.getChartName());
        rSub.setDataPoints(new ArrayList<>());
        subCharts.add(rSub);
        SubChart sSub = new SubChart();
        sSub.setName(SubChartType.STANDARD_DEVIATION.getChartName());
        sSub.setDataPoints(new ArrayList<>());
        subCharts.add(sSub);
        return subCharts;
    }
}
