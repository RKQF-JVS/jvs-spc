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
 * S图（标准差图）计算器
 *
 * <pre>
 * UCL = B4 × Sbar
 * CL  = Sbar
 * LCL = B3 × Sbar
 * </pre>
 */
@Component
public class StandardDeviationSubChart implements ISubChartCalculator {

    @Override
    public SubChart calculate(SubChartContext context) {
        List<BigDecimal> sList = context.getGroupStdDevs();
        BigDecimal sbar = context.getMeanStdDev();
        int sampleSize = context.getSampleSize();

        BigDecimal b3 = ControlLimitCoefficients.getB3(sampleSize);
        BigDecimal b4 = ControlLimitCoefficients.getB4(sampleSize);

        List<ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < sList.size(); i++) {
            points.add(ChartCalcUtils.createPoint(i + 1, sList.get(i)));
        }

        SubChart subChart = new SubChart();
        subChart.setName(SubChartType.STANDARD_DEVIATION.getChartName());
        subChart.setCl(sbar);
        subChart.setUcl(b4.multiply(sbar)
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setLcl(b3.multiply(sbar)
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setDataPoints(points);
        return subChart;
    }
}
