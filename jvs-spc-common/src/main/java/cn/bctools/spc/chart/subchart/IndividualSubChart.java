package cn.bctools.spc.chart.subchart;

import cn.bctools.spc.chart.constant.ChartCalcUtils;
import cn.bctools.spc.chart.constant.ChartConstants;
import cn.bctools.spc.chart.constant.SubChartType;
import cn.bctools.spc.model.ChartResult.ChartPoint;
import cn.bctools.spc.model.ChartResult.SubChart;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * I图（单值图）计算器
 *
 * <pre>
 * UCL = Xbar + 2.660 × MRbar
 * CL  = Xbar
 * LCL = Xbar - 2.660 × MRbar
 * </pre>
 */
@Component
public class IndividualSubChart implements ISubChartCalculator {

    @Override
    public SubChart calculate(SubChartContext context) {
        List<BigDecimal> values = context.getIndividualValues();
        BigDecimal xbar = context.getIndividualMean();
        BigDecimal mrbar = context.getMovingRangeMean();

        List<ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < values.size(); i++) {
            points.add(ChartCalcUtils.createPoint(i + 1, values.get(i)));
        }

        SubChart subChart = new SubChart();
        subChart.setName(SubChartType.INDIVIDUAL.getChartName());
        subChart.setCl(xbar);
        subChart.setUcl(xbar.add(ChartConstants.COEFFICIENT_I_CHART.multiply(mrbar))
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setLcl(xbar.subtract(ChartConstants.COEFFICIENT_I_CHART.multiply(mrbar))
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setUsl(context.getConfig().getUsl());
        subChart.setLsl(context.getConfig().getLsl());
        subChart.setDataPoints(points);
        return subChart;
    }
}
