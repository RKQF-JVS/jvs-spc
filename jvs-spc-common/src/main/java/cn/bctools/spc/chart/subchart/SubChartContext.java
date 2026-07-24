package cn.bctools.spc.chart.subchart;

import cn.bctools.spc.model.ChartConfig;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 子图计算上下文（共享中间计算结果）
 */
@Data
@Builder
public class SubChartContext {

    /** 单值列表（I-MR图使用） */
    private List<BigDecimal> individualValues;

    /** 移动极差列表 */
    private List<BigDecimal> movingRangeValues;

    /** 单值均值 */
    private BigDecimal individualMean;

    /** 移动极差均值 */
    private BigDecimal movingRangeMean;

    /** 分组均值列表 */
    private List<BigDecimal> groupMeans;

    /** 分组极差列表 */
    private List<BigDecimal> groupRanges;

    /** 分组标准差列表 */
    private List<BigDecimal> groupStdDevs;

    /** 总均值 */
    private BigDecimal overallMean;

    /** 平均极差 */
    private BigDecimal meanRange;

    /** 平均标准差 */
    private BigDecimal meanStdDev;

    /** 每组样本量 */
    private int sampleSize;

    /** 图表配置 */
    private ChartConfig config;
}
