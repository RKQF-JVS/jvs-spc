package cn.bctools.spc.chart.subchart;

import cn.bctools.spc.chart.constant.ChartCalcUtils;
import cn.bctools.spc.chart.constant.ChartConstants;
import cn.bctools.spc.chart.constant.ControlLimitCoefficients;
import cn.bctools.spc.chart.constant.SubChartType;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.model.ChartResult.SubChart;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Xbar图（均值图）计算器（基于极差）
 *
 * <pre>
 * UCL = Xbarbar + A2 × Rbar
 * CL  = Xbarbar
 * LCL = Xbarbar - A2 × Rbar
 * </pre>
 */
@Component
public class XbarSubChart implements ISubChartCalculator {

    @Override
    public SubChart calculate(SubChartContext context) {
        List<BigDecimal> xbarList = context.getGroupMeans();
        BigDecimal xbarbar = context.getOverallMean();
        BigDecimal rbar = context.getMeanRange();
        int sampleSize = context.getSampleSize();

        BigDecimal a2 = ControlLimitCoefficients.getA2(sampleSize);

        List<ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < xbarList.size(); i++) {
            points.add(ChartCalcUtils.createPoint(i + 1, xbarList.get(i)));
        }

        SubChart subChart = new SubChart();
        subChart.setName(SubChartType.XBAR.getChartName());
        subChart.setCl(xbarbar);
        subChart.setUcl(xbarbar.add(a2.multiply(rbar))
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setLcl(xbarbar.subtract(a2.multiply(rbar))
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setUsl(context.getConfig().getUsl());
        subChart.setLsl(context.getConfig().getLsl());
        subChart.setDataPoints(points);
        return subChart;
    }
}
