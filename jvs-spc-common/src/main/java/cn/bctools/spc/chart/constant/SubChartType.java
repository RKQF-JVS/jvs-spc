package cn.bctools.spc.chart.constant;

/**
 * 子图类型枚举
 */
public enum SubChartType {

    /** 单值图 */
    INDIVIDUAL("I图"),
    /** 移动极差图 */
    MOVING_RANGE("MR图"),
    /** 均值图 */
    XBAR("Xbar图"),
    /** 极差图 */
    RANGE("R图"),
    /** 标准差图 */
    STANDARD_DEVIATION("S图"),
    /** 不良率图 */
    PROPORTION("P图"),
    /** 缺陷数图 */
    COUNT("C图");

    private final String chartName;

    SubChartType(String chartName) {
        this.chartName = chartName;
    }

    public String getChartName() {
        return chartName;
    }
}
