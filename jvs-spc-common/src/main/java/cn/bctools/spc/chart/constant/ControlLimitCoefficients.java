package cn.bctools.spc.chart.constant;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 控制限系数表（计量型）
 * <p>系数与样本量 n 相关，用于 Xbar-R 图、Xbar-S 图和 I-MR 图的计算</p>
 */
public final class ControlLimitCoefficients {

    private static final Map<Integer, BigDecimal> A2_MAP = new HashMap<>();
    private static final Map<Integer, BigDecimal> D3_MAP = new HashMap<>();
    private static final Map<Integer, BigDecimal> D4_MAP = new HashMap<>();
    /** Xbar-S 图用：A3 系数 */
    private static final Map<Integer, BigDecimal> A3_MAP = new HashMap<>();
    /** Xbar-S 图用：B3 系数（S图下限） */
    private static final Map<Integer, BigDecimal> B3_MAP = new HashMap<>();
    /** Xbar-S 图用：B4 系数（S图上限） */
    private static final Map<Integer, BigDecimal> B4_MAP = new HashMap<>();
    /** Xbar-S 图用：C4 系数（无偏标准差修正） */
    private static final Map<Integer, BigDecimal> C4_MAP = new HashMap<>();

    static {
        // ===== Xbar-R 系数 =====
        A2_MAP.put(2, new BigDecimal("1.880"));
        A2_MAP.put(3, new BigDecimal("1.023"));
        A2_MAP.put(4, new BigDecimal("0.729"));
        A2_MAP.put(5, new BigDecimal("0.577"));
        A2_MAP.put(6, new BigDecimal("0.483"));
        A2_MAP.put(7, new BigDecimal("0.419"));
        A2_MAP.put(8, new BigDecimal("0.373"));
        A2_MAP.put(9, new BigDecimal("0.337"));
        A2_MAP.put(10, new BigDecimal("0.308"));

        D3_MAP.put(2, BigDecimal.ZERO);
        D3_MAP.put(3, BigDecimal.ZERO);
        D3_MAP.put(4, BigDecimal.ZERO);
        D3_MAP.put(5, BigDecimal.ZERO);
        D3_MAP.put(6, BigDecimal.ZERO);
        D3_MAP.put(7, new BigDecimal("0.076"));
        D3_MAP.put(8, new BigDecimal("0.136"));
        D3_MAP.put(9, new BigDecimal("0.184"));
        D3_MAP.put(10, new BigDecimal("0.223"));

        D4_MAP.put(2, new BigDecimal("3.267"));
        D4_MAP.put(3, new BigDecimal("2.574"));
        D4_MAP.put(4, new BigDecimal("2.282"));
        D4_MAP.put(5, new BigDecimal("2.114"));
        D4_MAP.put(6, new BigDecimal("2.004"));
        D4_MAP.put(7, new BigDecimal("1.924"));
        D4_MAP.put(8, new BigDecimal("1.864"));
        D4_MAP.put(9, new BigDecimal("1.816"));
        D4_MAP.put(10, new BigDecimal("1.777"));

        // ===== Xbar-S 系数 =====
        A3_MAP.put(2, new BigDecimal("2.659"));
        A3_MAP.put(3, new BigDecimal("1.954"));
        A3_MAP.put(4, new BigDecimal("1.628"));
        A3_MAP.put(5, new BigDecimal("1.427"));
        A3_MAP.put(6, new BigDecimal("1.287"));
        A3_MAP.put(7, new BigDecimal("1.182"));
        A3_MAP.put(8, new BigDecimal("1.099"));
        A3_MAP.put(9, new BigDecimal("1.032"));
        A3_MAP.put(10, new BigDecimal("0.975"));

        B3_MAP.put(2, BigDecimal.ZERO);
        B3_MAP.put(3, BigDecimal.ZERO);
        B3_MAP.put(4, BigDecimal.ZERO);
        B3_MAP.put(5, BigDecimal.ZERO);
        B3_MAP.put(6, new BigDecimal("0.030"));
        B3_MAP.put(7, new BigDecimal("0.118"));
        B3_MAP.put(8, new BigDecimal("0.185"));
        B3_MAP.put(9, new BigDecimal("0.239"));
        B3_MAP.put(10, new BigDecimal("0.284"));

        B4_MAP.put(2, new BigDecimal("3.267"));
        B4_MAP.put(3, new BigDecimal("2.568"));
        B4_MAP.put(4, new BigDecimal("2.266"));
        B4_MAP.put(5, new BigDecimal("2.089"));
        B4_MAP.put(6, new BigDecimal("1.970"));
        B4_MAP.put(7, new BigDecimal("1.882"));
        B4_MAP.put(8, new BigDecimal("1.815"));
        B4_MAP.put(9, new BigDecimal("1.761"));
        B4_MAP.put(10, new BigDecimal("1.716"));

        C4_MAP.put(2, new BigDecimal("0.7979"));
        C4_MAP.put(3, new BigDecimal("0.8862"));
        C4_MAP.put(4, new BigDecimal("0.9213"));
        C4_MAP.put(5, new BigDecimal("0.9400"));
        C4_MAP.put(6, new BigDecimal("0.9515"));
        C4_MAP.put(7, new BigDecimal("0.9594"));
        C4_MAP.put(8, new BigDecimal("0.9650"));
        C4_MAP.put(9, new BigDecimal("0.9693"));
        C4_MAP.put(10, new BigDecimal("0.9727"));
    }

    private ControlLimitCoefficients() {
    }

    public static BigDecimal getA2(int n) {
        return require(A2_MAP.get(n), n);
    }

    public static BigDecimal getD3(int n) {
        return require(D3_MAP.get(n), n);
    }

    public static BigDecimal getD4(int n) {
        return require(D4_MAP.get(n), n);
    }

    public static BigDecimal getA3(int n) {
        return require(A3_MAP.get(n), n);
    }

    public static BigDecimal getB3(int n) {
        return require(B3_MAP.get(n), n);
    }

    public static BigDecimal getB4(int n) {
        return require(B4_MAP.get(n), n);
    }

    public static BigDecimal getC4(int n) {
        return require(C4_MAP.get(n), n);
    }

    private static BigDecimal require(BigDecimal val, int n) {
        if (val == null) {
            throw new IllegalArgumentException("不支持的样本量 n=" + n + "，支持范围 2~10");
        }
        return val;
    }
}
