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
 * R图（极差图）计算器
 *
 * <pre>
 * UCL = D4 × Rbar
 * CL  = Rbar
 * LCL = D3 × Rbar
 * </pre>
 */
@Component
public class RangeSubChart implements ISubChartCalculator {

    @Override
    public SubChart calculate(SubChartContext context) {
        List<BigDecimal> rList = context.getGroupRanges();
        BigDecimal rbar = context.getMeanRange();
        int sampleSize = context.getSampleSize();

        BigDecimal d3 = ControlLimitCoefficients.getD3(sampleSize);
        BigDecimal d4 = ControlLimitCoefficients.getD4(sampleSize);

        List<ChartPoint> points = new ArrayList<>();
        for (int i = 0; i < rList.size(); i++) {
            points.add(ChartCalcUtils.createPoint(i + 1, rList.get(i)));
        }

        SubChart subChart = new SubChart();
        subChart.setName(SubChartType.RANGE.getChartName());
        subChart.setCl(rbar);
        subChart.setUcl(d4.multiply(rbar)
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setLcl(d3.multiply(rbar)
                .setScale(ChartConstants.CALC_SCALE, RoundingMode.HALF_UP));
        subChart.setDataPoints(points);
        return subChart;
    }
}
