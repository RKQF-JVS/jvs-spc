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
 * MR图（移动极差图）计算器
 *
 * <pre>
 * UCL = 3.267 × MRbar
 * CL  = MRbar
 * LCL = 0
 * </pre>
 */
@Component
public class MovingRangeSubChart implements ISubChartCalculator {

    @Override
    public SubChart calculate(SubChartContext context) {
        List<BigDecimal> mrValues = context.getMovingRangeValues();
        BigDecimal mrbar = context.getMovingRangeMean();

        List<ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < mrValues.size(); i++) {
            points.add(ChartCalcUtils.createPoint(i + 1, mrValues.get(i)));
        }

        SubChart subChart = new SubChart();
        subChart.setName(SubChartType.MOVING_RANGE.getChartName());
        subChart.setCl(mrbar);
        subChart.setUcl(ChartConstants.COEFFICIENT_MR_UCL.multiply(mrbar)
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setLcl(BigDecimal.ZERO);
        subChart.setDataPoints(points);
        return subChart;
    }
}
