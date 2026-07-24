package cn.bctools.spc.chart.constant;

import java.math.BigDecimal;

/**
 * 控制图计算共享常量
 */
public final class ChartConstants {

    private ChartConstants() {
    }

    /** BigDecimal运算精度 */
    public static final int CALC_SCALE = 6;

    /** 过程能力计算精度 */
    public static final int CAPABILITY_SCALE = 4;

    /** 3西格玛系数 */
    public static final BigDecimal THREE_SIGMA = BigDecimal.valueOf(3);

    /** 6西格玛系数 */
    public static final BigDecimal SIX_SIGMA = BigDecimal.valueOf(6);

    /** I图系数 2.660 */
    public static final BigDecimal COEFFICIENT_I_CHART = new BigDecimal("2.660");

    /** MR图UCL系数 3.267 */
    public static final BigDecimal COEFFICIENT_MR_UCL = new BigDecimal("3.267");

    /** PPM转换系数 */
    public static final long PPM_CONVERSION_FACTOR = 1_000_000L;

    /** 默认样本量 */
    public static final int DEFAULT_SAMPLE_SIZE = 5;

    /** 预警检查数据点数 */
    public static final int WARNING_CHECK_POINT_COUNT = 5;
}
