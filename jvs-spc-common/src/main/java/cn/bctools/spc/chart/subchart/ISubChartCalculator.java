package cn.bctools.spc.chart.subchart;

import cn.bctools.spc.model.ChartResult.SubChart;

/**
 * 子图计算器接口
 */
public interface ISubChartCalculator {

    /**
     * 计算子图
     *
     * @param context 计算上下文
     * @return 子图结果
     */
    SubChart calculate(SubChartContext context);
}
